package com.example.my_money.ui.transaction

import com.example.my_money.data.models.Account
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.PaymentMethod
import com.example.my_money.data.models.TransactionStatus
import com.example.my_money.data.models.TransactionType

// ============================================================================
// TransactionUiState
// ============================================================================
// 新增交易畫面的 UI 狀態管理
// 設計原理：
// 1. 集中管理所有 UI 狀態，便於測試和預覽
// 2. 分離表單輸入狀態和業務邏輯狀態
// 3. 提供預設值，簡化初始化
// ============================================================================
data class TransactionUiState(
    // 必填欄位
    val amount: String = "",
    val type: TransactionType = TransactionType.Expense,
    val selectedCategory: Category? = null,
    
    // 選填欄位
    val accountId: String = "",
    val selectedAccount: Account? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.Cash,
    val status: TransactionStatus = TransactionStatus.Cleared,
    val notes: String = "",
    val selectedDate: Long = System.currentTimeMillis(),
    
    // 類別列表、帳戶列表和支出方式列表
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val availablePaymentMethods: List<PaymentMethod> = PaymentMethod.values(),
    
    // 狀態標誌
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    
    // 表單驗證
    val amountError: String? = null,
    val categoryError: String? = null
) {
    companion object {
        // 根據付款方式返回可用的交易狀態列表
        fun getAvailableStatusesByPaymentMethod(paymentMethod: PaymentMethod): List<TransactionStatus> {
            return when (paymentMethod) {
                // 現金：立即完成，只有已結清
                PaymentMethod.Cash -> listOf(TransactionStatus.Cleared)
                
                // 信用卡：有帳單週期，支持所有狀態
                PaymentMethod.CreditCard -> listOf(
                    TransactionStatus.Pending,
                    TransactionStatus.Cleared,
                    TransactionStatus.Overdue,
                    TransactionStatus.Cancelled
                )
                
                // 電子支付：快速確認，待處理和已結清
                PaymentMethod.DigitalWallet -> listOf(
                    TransactionStatus.Pending,
                    TransactionStatus.Cleared,
                    TransactionStatus.Cancelled
                )
                
                // 銀行轉帳：需要確認時間，待處理和已結清
                PaymentMethod.BankTransfer -> listOf(
                    TransactionStatus.Pending,
                    TransactionStatus.Cleared,
                    TransactionStatus.Cancelled
                )
                
                // 其他：保守起見，支持所有狀態
                PaymentMethod.Other -> listOf(
                    TransactionStatus.Pending,
                    TransactionStatus.Cleared,
                    TransactionStatus.Overdue,
                    TransactionStatus.Cancelled
                )
            }
        }
    }
}
