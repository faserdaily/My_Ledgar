package com.example.my_money.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.data.models.Account
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType
import com.example.my_money.data.repositories.AccountRepository
import com.example.my_money.data.repositories.CategoryRepository
import com.example.my_money.data.repositories.TransactionRepository
import com.example.my_money.utils.DateUtils
import kotlinx.coroutines.launch

// ============================================================================
// HomeViewModel
// ============================================================================
// 主頁面的業務邏輯和狀態管理
// 設計原理：
// 1. 管理交易列表狀態
// 2. 與 TransactionRepository 交互獲取交易數據
// 3. 提供交易列表的加載和刷新邏輯
// ============================================================================
class HomeViewModel(
    private val userId: String = "",
    private val userAccount: String = ""
) : ViewModel() {
    private val transactionRepository: TransactionRepository = TransactionRepository()
    private val categoryRepository: CategoryRepository = CategoryRepository()
    private val accountRepository: AccountRepository = AccountRepository()
    
    // 交易列表狀態（原始數據）
    private var allTransactions: List<Transaction> = emptyList()
    
    // 交易列表狀態（篩選後）
    var transactions: List<Transaction> by mutableStateOf(emptyList())
        private set
    
    // 篩選狀態：帳戶 ID（null = 全部帳戶）
    private val _filterAccountId = mutableStateOf<String?>(null)
    val filterAccountId: String?
        get() = _filterAccountId.value
    
    // 篩選狀態：分類 ID（null = 全部分類）
    private val _filterCategoryId = mutableStateOf<String?>(null)
    val filterCategoryId: String?
        get() = _filterCategoryId.value
    
    // 篩選狀態：交易類型（null = 全部，Income = 只顯示收入，Expense = 只顯示支出）
    private val _filterType = mutableStateOf<TransactionType?>(null)
    val filterType: TransactionType?
        get() = _filterType.value
    
    // 帳戶列表狀態
    var accounts: List<Account> by mutableStateOf(emptyList())
        private set
    
    // 分類列表狀態（用於根據 categoryId 查找分類名稱）
    var categories: List<Category> by mutableStateOf(emptyList())
        private set
    
    // 分類 ID 映射表（重複 ID -> 保留 ID）
    private var categoryIdMapping: Map<String, String> = emptyMap()
    
    // 加載狀態
    var isLoading: Boolean by mutableStateOf(false)
        private set
    
    // 錯誤訊息
    var errorMessage: String? by mutableStateOf(null)
        private set
    
    init {
        loadTransactions()
        loadCategories()
        loadAccounts()
    }
    
    // 載入所有交易
    fun loadTransactions(): Unit {
        isLoading = true
        errorMessage = null
        
        viewModelScope.launch {
            try {
                // 根據 userId 進行客戶端過濾
                val userTransactions: List<Transaction> = if (userId.isNotEmpty()) {
                    transactionRepository.getTransactionsByUserId(userId)
                } else {
                    emptyList()
                }
                allTransactions = userTransactions
                // 應用當前篩選
                applyFilter()
            } catch (e: Exception) {
                errorMessage = "無法載入交易列表，請檢查網絡連接後重試"
            } finally {
                isLoading = false
            }
        }
    }
    
    // 載入所有分類
    fun loadCategories(): Unit {
        viewModelScope.launch {
            try {
                val allCategories: List<Category> = categoryRepository.getAllCategories()
                categories = allCategories
                // 載入分類 ID 映射表（用於處理重複分類的情況）
                categoryIdMapping = categoryRepository.getCategoryIdMapping()
            } catch (e: Exception) {
                // 分類載入失敗不影響主要功能，靜默處理
            }
        }
    }
    
    // 載入所有帳戶
    fun loadAccounts(): Unit {
        viewModelScope.launch {
            try {
                val userAccounts: List<Account> = if (userId.isNotEmpty()) {
                    accountRepository.getAccountsByUserId(userId)
                } else {
                    emptyList()
                }
                accounts = userAccounts
            } catch (e: Exception) {
                // 帳戶載入失敗不影響主要功能，靜默處理
            }
        }
    }
    
    // 根據 categoryId 取得分類名稱
    fun getCategoryName(categoryId: String): String {
        // 先嘗試直接查找
        var category: Category? = categories.find { it.id == categoryId }
        
        // 如果找不到，嘗試使用映射表（處理重複分類的情況）
        // 這會處理去重前創建的交易記錄，其 categoryId 可能指向被去重的分類
        if (category == null) {
            val mappedId: String? = categoryIdMapping[categoryId]
            if (mappedId != null) {
                category = categories.find { it.id == mappedId }
            }
        }
        
        // 如果還是找不到，返回 categoryId（這種情況應該很少見，通常是分類已被刪除）
        val result: String = if (category != null) {
            category.name
        } else {
            categoryId
        }
        return result
    }
    
    // 刷新交易列表
    fun refreshTransactions(): Unit {
        loadTransactions()
    }
    
    /**
     * 刪除交易
     * 
     * 功能：從 Firestore 刪除指定的交易，撤銷對帳戶餘額的影響，並刷新交易列表
     * 原理：
     * - 只有已結清的交易才影響餘額
     * - 只有交易日期在帳戶創建時間之後的交易才影響餘額
     * - 刪除交易時需要撤銷該交易對餘額的影響
     * 
     * @param transactionId 要刪除的交易 ID
     */
    fun deleteTransaction(transactionId: String): Unit {
        viewModelScope.launch {
            try {
                val accountRepository: AccountRepository = AccountRepository()
                
                // 先載入交易（獲取帳戶信息和交易詳情）
                val transaction: Transaction? = transactionRepository.getTransaction(transactionId)
                
                // 刪除交易
                val success: Boolean = transactionRepository.deleteTransaction(transactionId)
                
                if (success) {
                    // 撤銷交易的影響（只有已結清的交易才影響餘額）
                    if (transaction != null && 
                        transaction.status == TransactionStatus.Cleared && 
                        transaction.accountId != null) {
                        
                        val account: com.example.my_money.data.models.Account? = accountRepository.getAccount(transaction.accountId)
                        
                        if (account != null) {
                            // 檢查交易日期是否在帳戶創建時間之後
                            val accountCreatedAt: Long = DateUtils.convertDateToLong(account.createdAt)
                            val transactionDate: Long = DateUtils.convertDateToLong(transaction.date)
                            
                            if (transactionDate >= accountCreatedAt) {
                                // 只有交易日期在帳戶創建時間之後才撤銷影響
                                val balanceChange: Double = when (transaction.type) {
                                    TransactionType.Income -> -transaction.amount  // 撤銷收入
                                    TransactionType.Expense -> transaction.amount  // 撤銷支出
                                }
                                val newBalance: Double = account.balance + balanceChange
                                accountRepository.updateAccountBalance(transaction.accountId, newBalance)
                            }
                        }
                    }
                    
                    // 刪除成功後刷新交易列表
                    loadTransactions()
                } else {
                    errorMessage = "無法刪除交易，請檢查網絡連接後重試"
                }
            } catch (e: Exception) {
                errorMessage = "無法刪除交易，請檢查網絡連接後重試"
            }
        }
    }
    
    /**
     * 清除錯誤訊息
     * 
     * 功能：清除錯誤訊息狀態
     */
    fun clearError(): Unit {
        errorMessage = null
    }
    
    /**
     * 設置篩選帳戶
     * 
     * 功能：設置帳戶篩選（null = 全部帳戶）
     * 
     * @param accountId 帳戶 ID（null = 全部帳戶）
     */
    fun setFilterAccount(accountId: String?): Unit {
        _filterAccountId.value = accountId
        applyFilter()
    }
    
    /**
     * 設置篩選分類
     * 
     * 功能：設置分類篩選（null = 全部分類）
     * 檢查：如果選擇的分類在當前交易列表中不存在，則顯示錯誤提示並不設置篩選
     * 
     * @param categoryId 分類 ID（null = 全部分類）
     * @return Boolean 是否成功設置（true = 成功，false = 失敗，分類不存在於交易列表中）
     */
    fun setFilterCategory(categoryId: String?): Boolean {
        // 如果選擇「全部」，直接設置
        if (categoryId == null) {
            _filterCategoryId.value = null
            applyFilter()
            return true
        }
        
        // 檢查該分類是否存在於當前交易列表中（考慮其他篩選條件）
        val categoryExists: Boolean = checkCategoryExistsInTransactions(categoryId)
        
        if (!categoryExists) {
            // 分類不存在於交易列表中，顯示錯誤提示
            val categoryName: String = categories.find { it.id == categoryId }?.name ?: "該分類"
            errorMessage = "「$categoryName」在當前交易列表中不存在，無法選取"
            return false
        }
        
        // 分類存在，設置篩選
        _filterCategoryId.value = categoryId
        applyFilter()
        return true
    }
    
    /**
     * 檢查分類是否存在於交易列表中
     * 
     * 功能：根據當前的帳戶和類型篩選條件，檢查指定分類是否存在於交易列表中
     * 
     * @param categoryId 要檢查的分類 ID
     * @return Boolean 是否存在
     */
    private fun checkCategoryExistsInTransactions(categoryId: String): Boolean {
        var filtered = allTransactions
        
        // 先應用帳戶篩選（如果有的話）
        if (filterAccountId != null) {
            filtered = filtered.filter { it.accountId == filterAccountId }
        }
        
        // 再應用類型篩選（如果有的話）
        if (filterType != null) {
            filtered = filtered.filter { it.type == filterType }
        }
        
        // 檢查該分類是否存在於過濾後的交易列表中
        return filtered.any { it.categoryId == categoryId }
    }
    
    /**
     * 設置篩選類型
     * 
     * 功能：設置交易類型篩選（全部/收入/支出）
     * 注意：當改變交易類型時，會清除分類篩選（因為分類需要對應交易類型）
     * 
     * @param type 篩選類型（null = 全部，Income = 只顯示收入，Expense = 只顯示支出）
     */
    fun setFilterType(type: TransactionType?): Unit {
        _filterType.value = type
        // 改變交易類型時，清除分類篩選（因為分類需要對應交易類型）
        if (type != null && filterCategoryId != null) {
            // 檢查當前選中的分類是否與新的交易類型匹配
            val category: Category? = categories.find { it.id == filterCategoryId }
            if (category == null || category.type != type) {
                _filterCategoryId.value = null
            }
        }
        applyFilter()
    }
    
    /**
     * 取得可用分類列表（根據當前交易類型篩選）
     * 
     * 功能：根據當前選擇的交易類型，返回對應的分類列表
     * 
     * @return 可用分類列表
     */
    fun getAvailableCategories(): List<Category> {
        return if (filterType == null) {
            // 沒有選擇交易類型，返回所有分類
            categories
        } else {
            // 根據交易類型過濾分類
            categories.filter { it.type == filterType }
        }
    }
    
    /**
     * 取得帳戶名稱
     * 
     * 功能：根據帳戶 ID 取得帳戶名稱
     * 
     * @param accountId 帳戶 ID
     * @return 帳戶名稱，如果找不到則返回 accountId
     */
    fun getAccountName(accountId: String?): String {
        if (accountId == null) return "全部"
        val account: Account? = accounts.find { it.id == accountId }
        return account?.name ?: accountId
    }
    
    /**
     * 應用篩選
     * 
     * 功能：根據所有篩選條件過濾交易列表
     */
    private fun applyFilter(): Unit {
        var filtered = allTransactions
        
        // 1. 按帳戶篩選
        if (filterAccountId != null) {
            filtered = filtered.filter { it.accountId == filterAccountId }
        }
        
        // 2. 按分類篩選
        if (filterCategoryId != null) {
            filtered = filtered.filter { it.categoryId == filterCategoryId }
        }
        
        // 3. 按交易類型篩選
        if (filterType != null) {
            filtered = filtered.filter { it.type == filterType }
        }
        
        transactions = filtered
    }
}
