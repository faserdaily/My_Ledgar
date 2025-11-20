package com.example.my_money.ui.transaction

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_money.Logger
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.PaymentMethod
import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType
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
class TransactionViewModel : ViewModel() {
    private val transactionRepository: TransactionRepository = TransactionRepository()
    private val categoryRepository: CategoryRepository = CategoryRepository()
    
    var uiState: TransactionUiState by mutableStateOf(TransactionUiState())
        private set
    
    init {
        loadCategories()
    }
    
    // 載入類別列表
    private fun loadCategories(): Unit {
        Logger.log("【ViewModel】TransactionViewModel 開始載入類別列表", tag = "TransactionFlow_ViewModel")
        viewModelScope.launch {
            val allCategories: List<Category> = categoryRepository.getAllCategories()
            val expenseCategories: List<Category> = allCategories.filter { it.type == TransactionType.Expense }
            
            updateUiState { currentState: TransactionUiState ->
                val newState: TransactionUiState = currentState.copy(
                    categories = expenseCategories
                )
                newState
            }
            Logger.log("【ViewModel】類別列表載入完成，共 ${expenseCategories.size} 個類別", tag = "TransactionFlow_ViewModel")
        }
    }
    
    // 更新金額
    fun onAmountChanged(newAmount: String): Unit {
        Logger.log("【ViewModel】金額變化: \"$newAmount\"", tag = "TransactionFlow_ViewModel")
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
        Logger.log("【ViewModel】交易類型變化: ${newType.description}", tag = "TransactionFlow_ViewModel")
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
        Logger.log("【ViewModel】選擇類別: ${category.name}", tag = "TransactionFlow_ViewModel")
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
        Logger.log("【ViewModel】付款方式變化: ${newMethod.description}", tag = "TransactionFlow_ViewModel")
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                paymentMethod = newMethod
            )
            newState
        }
    }
    
    // 更新交易狀態
    fun onStatusChanged(newStatus: TransactionStatus): Unit {
        Logger.log("【ViewModel】交易狀態變化: ${newStatus.description}", tag = "TransactionFlow_ViewModel")
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                status = newStatus
            )
            newState
        }
    }
    
    // 更新備註
    fun onNotesChanged(newNotes: String): Unit {
        Logger.log("【ViewModel】備註變化: \"$newNotes\"", tag = "TransactionFlow_ViewModel")
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                notes = newNotes
            )
            newState
        }
    }
    
    // 更新日期
    fun onDateChanged(newDate: Long): Unit {
        Logger.log("【ViewModel】日期變化: $newDate", tag = "TransactionFlow_ViewModel")
        updateUiState { currentState: TransactionUiState ->
            val newState: TransactionUiState = currentState.copy(
                selectedDate = newDate
            )
            newState
        }
    }
    
    // 驗證表單
    private fun validateForm(): Boolean {
        Logger.log("【ViewModel】開始驗證表單", tag = "TransactionFlow_ViewModel")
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
        
        Logger.log("【ViewModel】表單驗證結果: $isValid", tag = "TransactionFlow_ViewModel")
        return isValid
    }
    
    // 提交表單
    fun onSubmitClick(onSuccess: () -> Unit): Unit {
        Logger.log("【ViewModel】使用者點擊提交按鈕", tag = "TransactionFlow_ViewModel")
        
        if (!validateForm()) {
            Logger.log("【ViewModel】表單驗證失敗", tag = "TransactionFlow_ViewModel")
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
                val transaction: Transaction = Transaction(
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
                    Logger.log("【ViewModel】交易新增成功，ID: $result", tag = "TransactionFlow_ViewModel")
                    updateUiState { currentState: TransactionUiState ->
                        val newState: TransactionUiState = currentState.copy(
                            isSaving = false,
                            successMessage = "交易新增成功！"
                        )
                        newState
                    }
                    onSuccess()
                } else {
                    Logger.log("【ViewModel】交易新增失敗", tag = "TransactionFlow_ViewModel")
                    updateUiState { currentState: TransactionUiState ->
                        val newState: TransactionUiState = currentState.copy(
                            isSaving = false,
                            error = "交易新增失敗，請重試"
                        )
                        newState
                    }
                }
            } catch (e: Exception) {
                Logger.log("【ViewModel】交易新增發生異常: ${e.message}", tag = "TransactionFlow_ViewModel")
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
