package com.example.my_money.ui.account

import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType

// ============================================================================
// AccountUiState
// ============================================================================
// 帳戶管理頁面的 UI 狀態管理
// 設計原理：
// 1. 管理帳戶列表和表單狀態
// 2. 管理加載、保存、錯誤狀態
// 3. 提供表單驗證錯誤信息
// ============================================================================
data class AccountUiState(
    // 帳戶列表
    val accounts: List<Account> = emptyList(),
    
    // 表單狀態
    val accountName: String = "",                           // 帳戶名稱
    val accountType: AccountType = AccountType.Cash,        // 帳戶類型
    val balance: String = "0.0",                            // 帳戶餘額
    val currency: String = "TWD",                           // 貨幣代碼
    val creditLimit: String = "",                           // 信用額度（可選）
    val notes: String = "",                                 // 備註
    
    // 操作狀態
    val isLoading: Boolean = false,                         // 是否正在加載
    val isSaving: Boolean = false,                          // 是否正在保存
    val isDeleting: Boolean = false,                        // 是否正在刪除
    
    // 錯誤和成功消息
    val error: String? = null,                              // 錯誤消息
    val successMessage: String? = null,                     // 成功消息
    
    // 表單驗證錯誤
    val accountNameError: String? = null,                   // 帳戶名稱錯誤
    val balanceError: String? = null,                       // 餘額錯誤
    val creditLimitError: String? = null,                   // 信用額度錯誤
    
    // 編輯狀態
    val editingAccountId: String? = null,                   // 正在編輯的帳戶 ID（null 表示新增）
    val showDeleteConfirmDialog: Boolean = false,           // 是否顯示刪除確認對話框
    val accountToDelete: String? = null                     // 待刪除的帳戶 ID
)
