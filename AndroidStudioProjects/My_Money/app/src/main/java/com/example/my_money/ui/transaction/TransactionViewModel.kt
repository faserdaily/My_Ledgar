package com.example.my_money.ui.transaction

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.PaymentMethod
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType
import com.example.my_money.data.repositories.AccountRepository
import com.example.my_money.data.repositories.CategoryRepository
import com.example.my_money.data.repositories.TransactionRepository
import com.example.my_money.utils.DateUtils
import kotlinx.coroutines.launch

// ============================================================================
// TransactionViewModel
// ============================================================================
// 新增/編輯交易畫面的業務邏輯和狀態管理
// 設計原理：
// 1. 管理表單狀態和驗證
// 2. 與 Repository 交互進行資料操作
// 3. 提供表單提交和驗證邏輯
// 4. 使用 mutableStateOf 實現 Compose 響應式狀態
// 5. 支援新增和編輯兩種模式
// ============================================================================
// 職責：
//  - 管理交易表單的 UI 狀態
//  - 處理表單欄位的變更和驗證
//  - 與 Firestore 進行資料的增刪改查
//  - 載入帳戶和分類列表
// ============================================================================
/**
 * 新增/編輯交易 ViewModel
 * 
 * @param userId 當前登入用戶的 ID（用於數據過濾和保存）
 * @param userAccount 當前登入用戶的帳號（用於顯示和日誌）
 */
class TransactionViewModel(
    private val userId: String = "",
    private val userAccount: String = ""
) : ViewModel() {
    /** 交易數據倉庫（負責與 Firestore 交互） */
    private val transactionRepository: TransactionRepository = TransactionRepository()
    
    /** 分類數據倉庫（負責加載分類列表） */
    private val categoryRepository: CategoryRepository = CategoryRepository()
    
    /** 帳戶數據倉庫（負責加載用戶帳戶列表） */
    private val accountRepository: AccountRepository = AccountRepository()
    
    /** 私有內部狀態 */
    private var _uiState: TransactionUiState by mutableStateOf(TransactionUiState())
    
    /** 公開暴露給外部使用 */
    val uiState: TransactionUiState
        get() = _uiState
    
    init {
        android.util.Log.d("TransactionViewModel", "ViewModel 初始化 - userId: $userId, userAccount: $userAccount")
        loadCategories()
        loadAccounts()
    }
    
    /**
     * 載入現有交易資料（編輯模式）
     * 
     * 功能：根據交易 ID 載入交易資料並填充表單
     * 原理：使用 viewModelScope.launch 在後台線程執行，避免阻塞 UI
     * 
     * @param transactionId 要編輯的交易 ID
     */
    fun loadTransaction(transactionId: String): Unit {
        viewModelScope.launch {
            try {
                updateUiState { currentState: TransactionUiState ->
                    currentState.copy(
                        isLoading = true,
                        error = null
                    )
                }
                
                val transaction: Transaction? = transactionRepository.getTransaction(transactionId)
                
                if (transaction != null) {
                    // 載入分類和帳戶列表（確保選項可用）
                    val allCategories: List<Category> = categoryRepository.getAllCategories()
                    val userAccounts: List<Account> = accountRepository.getAccountsByUserId(userId)
                    
                    // 找到對應的分類和帳戶
                    val category: Category? = allCategories.find { it.id == transaction.categoryId }
                    val account: Account? = if (transaction.accountId != null) {
                        userAccounts.find { it.id == transaction.accountId }
                    } else {
                        null
                    }
                    
                    // 轉換日期
                    val transactionDate: Long = DateUtils.convertDateToLong(transaction.date)
                    
                    // 根據付款方式過濾可用帳戶
                    val (filteredAccounts: List<Account>, accountError: String?) = 
                        filterAccountsByPaymentMethod(transaction.paymentMethod, userAccounts)
                    
                    updateUiState { currentState: TransactionUiState ->
                        currentState.copy(
                            editingTransactionId = transactionId,
                            amount = String.format("%.2f", transaction.amount),
                            type = transaction.type,
                            selectedCategory = category,
                            accountId = transaction.accountId ?: "",
                            selectedAccount = account,
                            paymentMethod = transaction.paymentMethod,
                            status = transaction.status,
                            notes = transaction.notes ?: "",
                            selectedDate = transactionDate,
                            categories = allCategories.filter { it.type == transaction.type },
                            accounts = userAccounts,
                            availableAccounts = filteredAccounts,
                            accountError = accountError,
                            paymentMethodError = if (filteredAccounts.isNotEmpty()) null else accountError,
                            isLoading = false
                        )
                    }
                } else {
                    updateUiState { currentState: TransactionUiState ->
                        currentState.copy(
                            isLoading = false,
                            error = "找不到該交易，可能已被刪除"
                        )
                    }
                }
            } catch (e: Exception) {
                updateUiState { currentState: TransactionUiState ->
                    currentState.copy(
                        isLoading = false,
                        error = "無法載入交易資料，請檢查網絡連接後重試"
                    )
                }
            }
        }
    }
    
    /**
     * 載入所有交易分類列表
     * 
     * 功能：從 CategoryRepository 獲取所有分類，過濾出支出分類
     * 原理：使用 viewModelScope.launch 在後台線程執行，避免阻塞 UI
     */
    private fun loadCategories(): Unit {
        viewModelScope.launch {
            val allCategories: List<Category> = categoryRepository.getAllCategories()
            val expenseCategories: List<Category> = allCategories.filter { it.type == TransactionType.Expense }
            
            updateUiState { currentState: TransactionUiState ->
                currentState.copy(categories = expenseCategories)
            }
        }
    }
    
    /**
     * 載入當前用戶的帳戶列表
     * 
     * 功能：從 AccountRepository 獲取當前用戶的所有帳戶
     * 原理：初始載入時顯示所有帳戶，讓用戶可以先選擇帳戶，然後付款方式會自動調整
     */
    private fun loadAccounts(): Unit {
        viewModelScope.launch {
            val userAccounts: List<Account> = accountRepository.getAccountsByUserId(userId)
            
            updateUiState { currentState: TransactionUiState ->
                // 初始載入時顯示所有帳戶，不進行過濾
                // 這樣用戶可以先選擇帳戶，付款方式會根據帳戶類型自動調整
                currentState.copy(
                    accounts = userAccounts,
                    availableAccounts = userAccounts,
                    accountError = if (userAccounts.isEmpty()) "請先創建帳戶" else null,
                    paymentMethodError = null
                )
            }
        }
    }
    
    /**
     * 帳戶選擇事件處理
     * 
     * 功能：當用戶選擇帳戶時，更新 UI 狀態並根據帳戶類型調整可用的付款方式
     * 原理：不同帳戶類型支持不同的付款方式（如現金帳戶只支持現金支付）
     * 
     * @param account 選中的帳戶對象
     */
    fun onAccountSelected(account: Account): Unit {
        updateUiState { currentState: TransactionUiState ->
            // 根據帳戶類型取得對應的支出方式列表
            val availablePaymentMethods: List<com.example.my_money.data.models.PaymentMethod> = 
                com.example.my_money.data.models.PaymentMethod.getPaymentMethodsByAccountType(account.type)
            
            // 如果當前選擇的支出方式不在可用列表中，則選擇第一個可用的支出方式
            val newPaymentMethod: com.example.my_money.data.models.PaymentMethod = 
                if (availablePaymentMethods.contains(currentState.paymentMethod)) {
                    currentState.paymentMethod
                } else {
                    availablePaymentMethods.firstOrNull() ?: com.example.my_money.data.models.PaymentMethod.Cash
                }
            
            // 根據新的付款方式過濾可用帳戶
            val (filteredAccounts: List<Account>, accountError: String?) = 
                filterAccountsByPaymentMethod(newPaymentMethod, currentState.accounts)
            
            currentState.copy(
                selectedAccount = account,
                accountId = account.id ?: "",
                paymentMethod = newPaymentMethod,
                availablePaymentMethods = availablePaymentMethods,
                availableAccounts = filteredAccounts,
                accountError = accountError,
                paymentMethodError = if (filteredAccounts.isNotEmpty()) null else accountError
            )
        }
    }
    
    /**
     * 金額變更事件處理
     * 
     * 功能：更新表單中的金額字段，並清除之前的金額驗證錯誤
     * 
     * @param newAmount 新的金額字符串
     */
    fun onAmountChanged(newAmount: String): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                amount = newAmount,
                amountError = null
            )
        }
    }
    
    /**
     * 交易類型變更事件處理
     * 
     * 功能：更新交易類型，清除之前選擇的分類，並重新加載該類型的分類列表
     * 
     * @param newType 新的交易類型（收入或支出）
     */
    fun onTypeChanged(newType: TransactionType): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                type = newType,
                selectedCategory = null
            )
        }
        loadCategoriesByType(newType)
    }
    
    /**
     * 根據交易類型載入分類列表
     * 
     * 功能：從 CategoryRepository 獲取指定類型的分類
     * 原理：使用 viewModelScope.launch 在後台線程執行
     * 
     * @param type 交易類型（收入或支出）
     */
    private fun loadCategoriesByType(type: TransactionType): Unit {
        viewModelScope.launch {
            val allCategories: List<Category> = categoryRepository.getAllCategories()
            val filteredCategories: List<Category> = allCategories.filter { it.type == type }
            
            updateUiState { currentState: TransactionUiState ->
                currentState.copy(categories = filteredCategories)
            }
        }
    }
    
    /**
     * 分類選擇事件處理
     * 
     * 功能：更新選中的分類，並清除之前的分類驗證錯誤
     * 
     * @param category 選中的分類對象
     */
    fun onCategorySelected(category: Category): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                selectedCategory = category,
                categoryError = null
            )
        }
    }
    
    /**
     * 付款方式變更事件處理
     * 
     * 功能：更新表單中的付款方式，並根據付款方式過濾可用帳戶
     * 原理：不同付款方式需要對應類型的帳戶（如信用卡付款需要信用卡帳戶）
     * 
     * @param newMethod 新的付款方式
     */
    fun onPaymentMethodChanged(newMethod: PaymentMethod): Unit {
        updateUiState { currentState: TransactionUiState ->
            // 根據付款方式過濾可用帳戶
            val (filteredAccounts: List<Account>, accountError: String?) = 
                filterAccountsByPaymentMethod(newMethod, currentState.accounts)
            
            // 如果當前選擇的帳戶不在過濾後的列表中，清除選擇
            val newSelectedAccount: Account? = if (currentState.selectedAccount != null && 
                filteredAccounts.contains(currentState.selectedAccount)) {
                currentState.selectedAccount
            } else {
                null
            }
            
            currentState.copy(
                paymentMethod = newMethod,
                availableAccounts = filteredAccounts,
                selectedAccount = newSelectedAccount,
                accountId = newSelectedAccount?.id ?: "",
                accountError = accountError,
                paymentMethodError = if (filteredAccounts.isNotEmpty()) null else accountError
            )
        }
    }
    
    /**
     * 交易狀態變更事件處理
     * 
     * 功能：更新表單中的交易狀態
     * 
     * @param newStatus 新的交易狀態
     */
    fun onStatusChanged(newStatus: TransactionStatus): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(status = newStatus)
        }
    }
    
    /**
     * 備註變更事件處理
     * 
     * 功能：更新表單中的備註字段
     * 
     * @param newNotes 新的備註文本
     */
    fun onNotesChanged(newNotes: String): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(notes = newNotes)
        }
    }
    
    /**
     * 日期變更事件處理
     * 
     * 功能：更新表單中的交易日期
     * 
     * @param newDate 新的日期時間戳（毫秒）
     */
    fun onDateChanged(newDate: Long): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(selectedDate = newDate)
        }
    }
    
    /**
     * 根據付款方式取得帳戶類型名稱（用於錯誤訊息）
     * 
     * @param paymentMethod 付款方式
     * @return 帳戶類型名稱，如果無法對應則返回空字串
     */
    private fun getAccountTypeName(paymentMethod: PaymentMethod): String {
        return when (paymentMethod) {
            PaymentMethod.Cash -> "現金"
            PaymentMethod.CreditCard -> "信用卡"
            PaymentMethod.DigitalWallet -> "電子支付"
            PaymentMethod.BankTransfer -> "銀行帳戶"
            PaymentMethod.Other -> ""
        }
    }
    
    /**
     * 生成帳戶錯誤訊息（當沒有可用帳戶時）
     * 
     * @param paymentMethod 付款方式
     * @return 錯誤訊息，如果有可用帳戶則返回 null
     */
    private fun getAccountErrorMessage(paymentMethod: PaymentMethod): String? {
        val accountTypeName: String = getAccountTypeName(paymentMethod)
        return if (accountTypeName.isNotEmpty()) {
            "請先創建 $accountTypeName 帳戶"
        } else {
            null
        }
    }
    
    /**
     * 驗證表單數據
     * 
     * 功能：檢查必填字段（金額、分類、付款方式）是否有效
     * 原理：
     * - 金額必須大於 0
     * - 分類必須被選擇
     * - 付款方式必須有對應類型的帳戶可用
     * - 驗證失敗時設置相應的錯誤信息
     * 
     * @return 表單是否有效（true 表示有效，false 表示無效）
     */
    private fun validateForm(): Boolean {
        var isValid: Boolean = true
        var amountError: String? = null
        var categoryError: String? = null
        var paymentMethodError: String? = null
        
        // 驗證金額
        val amount: Double = uiState.amount.toDoubleOrNull() ?: 0.0
        if (amount <= 0) {
            amountError = "金額必須大於 0"
            isValid = false
        }
        
        // 驗證類別
        if (uiState.selectedCategory == null) {
            categoryError = "請選擇類別"
            isValid = false
        }
        
        // 驗證付款方式是否有對應的帳戶
        if (uiState.availableAccounts.isEmpty()) {
            paymentMethodError = getAccountErrorMessage(uiState.paymentMethod)
            if (paymentMethodError != null) {
                isValid = false
            }
        }
        
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                amountError = amountError,
                categoryError = categoryError,
                paymentMethodError = paymentMethodError
            )
        }
        
        return isValid
    }
    
    /**
     * 提交表單事件處理
     * 
     * 功能：驗證表單，保存交易到 Firestore，處理成功和失敗情況
     * 原理：
     * 1. 驗證表單數據
     * 2. 設置 isSaving 為 true 禁用提交按鈕
     * 3. 在後台線程創建 Transaction 對象並保存
     * 4. 根據結果更新 UI 狀態
     * 5. 調用成功回呼返回首頁
     * 
     * @param onSuccess 保存成功後的回呼函式
     */
    fun onSubmitClick(onSuccess: () -> Unit): Unit {
        
        if (!validateForm()) {
            return
        }
        
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(
                isSaving = true,
                error = null
            )
        }
        
        viewModelScope.launch {
            try {
                val amount: Double = uiState.amount.toDouble()
                val isEditing: Boolean = uiState.editingTransactionId != null
                
                if (isEditing) {
                    // 編輯模式：更新現有交易
                    android.util.Log.d("TransactionViewModel", "更新交易 - transactionId: ${uiState.editingTransactionId}")
                    
                    // 先載入舊交易（用於撤銷舊交易的餘額影響）
                    val oldTransaction: Transaction? = transactionRepository.getTransaction(uiState.editingTransactionId!!)
                    
                    val transaction: Transaction = Transaction(
                        id = uiState.editingTransactionId,
                        userId = userId,
                        userAccount = userAccount,
                        amount = amount,
                        type = uiState.type,
                        categoryId = uiState.selectedCategory?.id ?: "",
                        accountId = uiState.accountId.ifEmpty { null },
                        paymentMethod = uiState.paymentMethod,
                        status = uiState.status,
                        notes = uiState.notes.ifEmpty { null },
                        date = uiState.selectedDate
                    )
                    
                    val result: Boolean = transactionRepository.updateTransaction(transaction)
                    
                    if (result) {
                        // 撤銷舊交易的影響（如果舊交易是已結清狀態）
                        if (oldTransaction != null && 
                            oldTransaction.status == TransactionStatus.Cleared && 
                            oldTransaction.accountId != null) {
                            val oldTransactionDate: Long = DateUtils.convertDateToLong(oldTransaction.date)
                            updateAccountBalance(
                                accountId = oldTransaction.accountId,
                                transactionType = oldTransaction.type,
                                amount = oldTransaction.amount,
                                transactionDate = oldTransactionDate,
                                isAdd = false  // 撤銷
                            )
                        }
                        
                        // 應用新交易的影響（如果新交易是已結清狀態）
                        if (transaction.status == TransactionStatus.Cleared && transaction.accountId != null) {
                            val newTransactionDate: Long = DateUtils.convertDateToLong(transaction.date)
                            updateAccountBalance(
                                accountId = transaction.accountId,
                                transactionType = transaction.type,
                                amount = transaction.amount,
                                transactionDate = newTransactionDate,
                                isAdd = true  // 應用
                            )
                        }
                        
                        updateUiState { currentState: TransactionUiState ->
                            currentState.copy(
                                isSaving = false,
                                successMessage = "交易更新成功！"
                            )
                        }
                        onSuccess()
                    } else {
                        updateUiState { currentState: TransactionUiState ->
                            currentState.copy(
                                isSaving = false,
                                error = "無法更新交易，請檢查網絡連接後重試"
                            )
                        }
                    }
                } else {
                    // 新增模式：創建新交易
                    android.util.Log.d("TransactionViewModel", "新增交易 - userId: $userId, userAccount: $userAccount")
                    val transaction: Transaction = Transaction(
                        userId = userId,
                        userAccount = userAccount,
                        amount = amount,
                        type = uiState.type,
                        categoryId = uiState.selectedCategory?.id ?: "",
                        accountId = uiState.accountId.ifEmpty { null },
                        paymentMethod = uiState.paymentMethod,
                        status = uiState.status,
                        notes = uiState.notes.ifEmpty { null },
                        date = uiState.selectedDate
                    )
                    
                    val result: String? = transactionRepository.addTransaction(transaction)
                    
                    if (result != null) {
                        // 更新帳戶餘額（只有已結清的交易才影響餘額）
                        if (transaction.status == TransactionStatus.Cleared && transaction.accountId != null) {
                            val transactionDate: Long = DateUtils.convertDateToLong(transaction.date)
                            updateAccountBalance(
                                accountId = transaction.accountId,
                                transactionType = transaction.type,
                                amount = transaction.amount,
                                transactionDate = transactionDate,
                                isAdd = true
                            )
                        }
                        
                        updateUiState { currentState: TransactionUiState ->
                            currentState.copy(
                                isSaving = false,
                                successMessage = "交易新增成功！"
                            )
                        }
                        onSuccess()
                    } else {
                        updateUiState { currentState: TransactionUiState ->
                            currentState.copy(
                                isSaving = false,
                                error = "無法新增交易，請檢查網絡連接後重試"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                updateUiState { currentState: TransactionUiState ->
                    currentState.copy(
                        isSaving = false,
                        error = "操作失敗，請檢查網絡連接後重試"
                    )
                }
            }
        }
    }
    
    /**
     * 清除錯誤訊息
     * 
     * 功能：清除 UI 狀態中的錯誤訊息
     */
    fun clearError(): Unit {
        updateUiState { currentState: TransactionUiState ->
            currentState.copy(error = null)
        }
    }
    
    /**
     * 根據付款方式過濾可用帳戶
     * 
     * @param paymentMethod 付款方式
     * @param accounts 所有帳戶列表
     * @return Pair<過濾後的帳戶列表, 錯誤訊息（如果沒有可用帳戶）>
     */
    private fun filterAccountsByPaymentMethod(
        paymentMethod: PaymentMethod,
        accounts: List<Account>
    ): Pair<List<Account>, String?> {
        val accountTypes: List<com.example.my_money.data.models.AccountType> = 
            com.example.my_money.data.models.PaymentMethod.getAccountTypesByPaymentMethod(paymentMethod)
        val filteredAccounts: List<Account> = accounts.filter { account: Account ->
            accountTypes.contains(account.type)
        }
        val accountError: String? = if (filteredAccounts.isEmpty()) {
            getAccountErrorMessage(paymentMethod)
        } else {
            null
        }
        return Pair(filteredAccounts, accountError)
    }
    
    /**
     * 更新帳戶餘額（根據交易）
     * 
     * 功能：根據交易類型和金額更新帳戶餘額
     * 原理：
     * - 只有已結清的交易才影響餘額
     * - 只有交易日期在帳戶創建時間之後的交易才影響餘額
     * - 收入：餘額增加；支出：餘額減少
     * 
     * @param accountId 帳戶 ID（null 表示未指定帳戶，不更新）
     * @param transactionType 交易類型（收入/支出）
     * @param amount 交易金額
     * @param transactionDate 交易日期（時間戳）
     * @param isAdd true=增加影響，false=撤銷影響（用於編輯或刪除）
     */
    private suspend fun updateAccountBalance(
        accountId: String?,
        transactionType: TransactionType,
        amount: Double,
        transactionDate: Long,
        isAdd: Boolean
    ) {
        if (accountId == null || accountId.isEmpty()) {
            return  // 沒有指定帳戶，不更新
        }
        
        val account: Account? = accountRepository.getAccount(accountId)
        if (account == null) {
            android.util.Log.w("TransactionViewModel", "帳戶不存在: $accountId")
            return  // 帳戶不存在
        }
        
        // 檢查交易日期是否在帳戶創建時間之後
        val accountCreatedAt: Long = DateUtils.convertDateToLong(account.createdAt)
        if (transactionDate < accountCreatedAt) {
            // 交易日期早於帳戶創建時間，不影響餘額
            android.util.Log.d("TransactionViewModel", "交易日期 ($transactionDate) 早於帳戶創建時間 ($accountCreatedAt)，不影響餘額")
            return
        }
        
        // 計算餘額變化
        val balanceChange: Double = when (transactionType) {
            TransactionType.Income -> if (isAdd) amount else -amount
            TransactionType.Expense -> if (isAdd) -amount else amount
        }
        
        val newBalance: Double = account.balance + balanceChange
        android.util.Log.d("TransactionViewModel", "更新帳戶餘額: ${account.name} ($accountId) - 舊餘額: ${account.balance}, 變化: $balanceChange, 新餘額: $newBalance")
        
        val success: Boolean = accountRepository.updateAccountBalance(accountId, newBalance)
        if (!success) {
            android.util.Log.e("TransactionViewModel", "更新帳戶餘額失敗: $accountId")
        }
    }
    
    
    /**
     * 更新 UI 狀態的通用方法
     * 
     * 功能：使用函式式編程更新 UI 狀態，確保狀態更新的一致性
     * 原理：
     * - 接收一個轉換函式，該函式接收當前狀態並返回新狀態
     * - 這樣可以確保狀態更新是原子性的，避免競態條件
     * - 所有狀態變更都通過此方法進行，便於追蹤和調試
     * 
     * @param update 狀態轉換函式（參數：當前狀態，返回值：新狀態）
     */
    private fun updateUiState(update: (TransactionUiState) -> TransactionUiState): Unit {
        _uiState = update(_uiState)
    }
}
