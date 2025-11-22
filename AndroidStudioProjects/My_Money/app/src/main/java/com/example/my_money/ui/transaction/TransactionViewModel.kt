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
import kotlinx.coroutines.launch

// ============================================================================
// TransactionViewModel
// ============================================================================
// 新增交易畫面的業務邏輯和狀態管理
// 設計原理：
// 1. 管理表單狀態和驗證
// 2. 與 Repository 交互進行資料操作
// 3. 提供表單提交和驗證邏輯
// ============================================================================
class TransactionViewModel(
    private val userId: String = "",
    private val userAccount: String = ""
) : ViewModel() {
    private val transactionRepository: TransactionRepository = TransactionRepository()
    private val categoryRepository: CategoryRepository = CategoryRepository()
    private val accountRepository: AccountRepository = AccountRepository()
    
    var uiState: TransactionUiState by mutableStateOf(TransactionUiState())
        private set
    
    init {
        android.util.Log.d("TransactionViewModel", "ViewModel 初始化 - userId: $userId, userAccount: $userAccount")
        loadCategories()
        loadAccounts()
    }
    
    // 載入類別列表
    private fun loadCategories(): Unit {
        viewModelScope.launch {
            val allCategories: List<Category> = categoryRepository.getAllCategories()
            val expenseCategories: List<Category> = allCategories.filter { it.type == TransactionType.Expense }
            
            updateUiState { currentState: TransactionUiState ->
                val newState: TransactionUiState = currentState.copy(
                    categories = expenseCategories
                )
                newState
            }
        }
    }
    
    // 載入帳戶列表
    private fun loadAccounts(): Unit {
        viewModelScope.launch {
            val userAccounts: List<Account> = accountRepository.getAccountsByUserId(userId)
            
            updateUiState { currentState: TransactionUiState ->
                val newState: TransactionUiState = currentState.copy(
                    accounts = userAccounts
                )
                newState
            }
        }
    }
    
    // 選擇帳戶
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
            
            val newState: TransactionUiState = currentState.copy(
                selectedAccount = account,
                accountId = account.id ?: "",
                paymentMethod = newPaymentMethod,
                availablePaymentMethods = availablePaymentMethods
            )
            newState
        }
    }
    
    // 更新金額
    fun onAmountChanged(newAmount: String): Unit {
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                amount = newAmount,
                amountError = null
            )
            newState
        }
    }
    
    // 更新交易類型
    fun onTypeChanged(newType: TransactionType): Unit {
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                type = newType,
                selectedCategory = null
            )
            newState
        }
        loadCategoriesByType(newType)
    }
    
    // 根據類型載入類別
    private fun loadCategoriesByType(type: TransactionType): Unit {
        viewModelScope.launch {
            val allCategories: List<Category> = categoryRepository.getAllCategories()
            val filteredCategories: List<Category> = allCategories.filter { it.type == type }
            
            updateUiState { currentState: TransactionUiState ->
                val newState: TransactionUiState = currentState.copy(
                    categories = filteredCategories
                )
                newState
            }
        }
    }
    
    // 選擇類別
    fun onCategorySelected(category: Category): Unit {
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                selectedCategory = category,
                categoryError = null
            )
            newState
        }
    }
    
    // 更新付款方式
    fun onPaymentMethodChanged(newMethod: PaymentMethod): Unit {
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                paymentMethod = newMethod
            )
            newState
        }
    }
    
    // 更新交易狀態
    fun onStatusChanged(newStatus: TransactionStatus): Unit {
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                status = newStatus
            )
            newState
        }
    }
    
    // 更新備註
    fun onNotesChanged(newNotes: String): Unit {
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                notes = newNotes
            )
            newState
        }
    }
    
    // 更新日期
    fun onDateChanged(newDate: Long): Unit {
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                selectedDate = newDate
            )
            newState
        }
    }
    
    // 驗證表單
    private fun validateForm(): Boolean {
        var isValid: Boolean = true
        var amountError: String? = null
        var categoryError: String? = null
        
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
        
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                amountError = amountError,
                categoryError = categoryError
            )
            newState
        }
        
        return isValid
    }
    
    // 提交表單
    fun onSubmitClick(onSuccess: () -> Unit): Unit {
        
        if (!validateForm()) {
            return
        }
        
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                isSaving = true,
                error = null
            )
            newState
        }
        
        viewModelScope.launch {
            try {
                val amount: Double = uiState.amount.toDouble()
                android.util.Log.d("TransactionViewModel", "新增交易 - userId: $userId, userAccount: $userAccount")
                val transaction: Transaction = Transaction(
                    userId = userId,  // 存儲 userId（Firestore 文件 ID）用於數據過濾
                    userAccount = userAccount,  // 存儲用戶帳號用於 Firestore 中顯示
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
                    updateUiState { currentState: TransactionUiState ->
                        val newState: TransactionUiState = currentState.copy(
                            isSaving = false,
                            successMessage = "交易新增成功！"
                        )
                        newState
                    }
                    onSuccess()
                } else {
                    updateUiState { currentState: TransactionUiState ->
                        val newState: TransactionUiState = currentState.copy(
                            isSaving = false,
                            error = "交易新增失敗，請重試"
                        )
                        newState
                    }
                }
            } catch (e: Exception) {
                updateUiState { currentState: TransactionUiState ->
                    val newState: TransactionUiState = currentState.copy(
                        isSaving = false,
                        error = "發生錯誤: ${e.message}"
                    )
                    newState
                }
            }
        }
    }
    
    // 更新 UI 狀態的通用方法
    private fun updateUiState(update: (TransactionUiState) -> TransactionUiState): Unit {
        val currentState: TransactionUiState = uiState
        uiState = update(currentState)
    }
}
