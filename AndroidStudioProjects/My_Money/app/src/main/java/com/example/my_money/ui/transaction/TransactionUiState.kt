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
    // ========== 必填欄位 ==========
    /** 交易金額（字符串格式，用於表單輸入） */
    val amount: String = "",
    
    /** 交易類型（收入或支出） */
    val type: TransactionType = TransactionType.Expense,
    
    /** 選中的交易分類（null 表示未選擇） */
    val selectedCategory: Category? = null,
    
    // ========== 選填欄位 ==========
    /** 帳戶 ID（用於識別交易所屬帳戶） */
    val accountId: String = "",
    
    /** 選中的帳戶對象（包含帳戶詳細信息） */
    val selectedAccount: Account? = null,
    
    /** 付款方式（現金、信用卡、電子支付等） */
    val paymentMethod: PaymentMethod = PaymentMethod.Cash,
    
    /** 交易狀態（待處理、已結清、逾期等） */
    val status: TransactionStatus = TransactionStatus.Cleared,
    
    /** 交易備註（可選的額外說明） */
    val notes: String = "",
    
    /** 交易日期（毫秒時間戳，預設為當前時間） */
    val selectedDate: Long = System.currentTimeMillis(),
    
    // ========== 下拉選單數據 ==========
    /** 所有可用的交易分類列表 */
    val categories: List<Category> = emptyList(),
    
    /** 所有可用的帳戶列表（完整列表） */
    val accounts: List<Account> = emptyList(),
    
    /** 根據付款方式過濾後的可用帳戶列表 */
    val availableAccounts: List<Account> = emptyList(),
    
    /** 所有可用的付款方式列表 */
    val availablePaymentMethods: List<PaymentMethod> = PaymentMethod.values(),
    
    // ========== 編輯模式 ==========
    /** 正在編輯的交易 ID（null 表示新增模式） */
    val editingTransactionId: String? = null,
    
    // ========== 加載狀態 ==========
    /** 是否正在加載數據（如分類、帳戶列表） */
    val isLoading: Boolean = false,
    
    /** 是否正在保存交易 */
    val isSaving: Boolean = false,
    
    /** 全局錯誤信息（用於顯示操作失敗信息） */
    val error: String? = null,
    
    /** 成功信息（用於顯示操作成功提示） */
    val successMessage: String? = null,
    
    // ========== 表單驗證錯誤 ==========
    /** 金額欄位的驗證錯誤信息（null 表示無錯誤） */
    val amountError: String? = null,
    
    /** 分類欄位的驗證錯誤信息（null 表示無錯誤） */
    val categoryError: String? = null,
    
    /** 付款方式欄位的驗證錯誤信息（null 表示無錯誤） */
    val paymentMethodError: String? = null,
    
    /** 帳戶欄位的驗證錯誤信息（null 表示無錯誤，用於提示用戶創建對應類型的帳戶） */
    val accountError: String? = null
) {
    companion object {
        /**
         * 根據付款方式返回可用的交易狀態列表
         * 
         * 設計原理：不同的付款方式有不同的交易生命週期
         * - 現金：立即完成，無待處理狀態
         * - 信用卡：有帳單週期，支持完整的狀態流程
         * - 電子支付/銀行轉帳：需要確認時間，支持待處理和已結清
         * 
         * @param paymentMethod 付款方式（現金、信用卡、電子支付等）
         * @return 該付款方式支持的交易狀態列表
         */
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
