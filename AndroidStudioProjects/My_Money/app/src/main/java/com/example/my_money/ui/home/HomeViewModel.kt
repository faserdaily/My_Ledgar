package com.example.my_money.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.repositories.CategoryRepository
import com.example.my_money.data.repositories.TransactionRepository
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
    
    // 交易列表狀態
    var transactions: List<Transaction> by mutableStateOf(emptyList())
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
                transactions = userTransactions
            } catch (e: Exception) {
                errorMessage = "載入交易列表失敗：${e.message}"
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
     * 功能：從 Firestore 刪除指定的交易，並刷新交易列表
     * 
     * @param transactionId 要刪除的交易 ID
     * @return 刪除是否成功
     */
    fun deleteTransaction(transactionId: String): Unit {
        viewModelScope.launch {
            try {
                val success: Boolean = transactionRepository.deleteTransaction(transactionId)
                if (success) {
                    // 刪除成功後刷新交易列表
                    loadTransactions()
                } else {
                    errorMessage = "刪除交易失敗"
                }
            } catch (e: Exception) {
                errorMessage = "刪除交易失敗：${e.message}"
            }
        }
    }
}
