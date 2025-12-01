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
            } catch (e: Exception) {
                // 分類載入失敗不影響主要功能，靜默處理
            }
        }
    }
    
    // 根據 categoryId 取得分類名稱
    fun getCategoryName(categoryId: String): String {
        val category: Category? = categories.find { it.id == categoryId }
        val result: String = category?.name ?: categoryId
        return result
    }
    
    // 刷新交易列表
    fun refreshTransactions(): Unit {
        loadTransactions()
    }
}
