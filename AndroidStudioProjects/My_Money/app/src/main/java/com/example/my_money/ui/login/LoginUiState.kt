package com.example.my_money.ui.login

// ============================================================================
// UI 狀態資料類別 (LoginUiState)
// ============================================================================
// 以 MVVM 架構呈現首頁登入畫面的狀態。
// 設計原理：
// 1. 使用不可變 data class，讓 ViewModel 更新時透過 copy() 觸發 Compose 重組
// 2. 包含登入錯誤訊息、載入狀態等欄位
// 3. 包含重設密碼對話框的狀態管理
// ============================================================================

data class LoginUiState(                                // 主要屬性 =====================================================
    val account: String = "",                           //  - `account` - 帳號輸入
    val password: String = "",                          //  - `password` - 密碼輸入
    val isPasswordVisible: Boolean = false,             //  - `isPasswordVisible` - 是否顯示密碼明碼
    val loginError: String? = null,                     //  - `loginError` - 登入錯誤訊息
    val isLoggingIn: Boolean = false,                   //  - `isLoggingIn` - 是否正在登入
    val showForgotPasswordDialog: Boolean = false,      //  - `showForgotPasswordDialog` - 是否顯示重設密碼對話框
    val forgotPasswordAccount: String = "",             //  - `forgotPasswordAccount` - 重設密碼對話框中的帳號輸入
    val forgotPasswordError: String? = null,            //  - `forgotPasswordError` - 重設密碼錯誤訊息
    val forgotPasswordSuccessMessage: String? = null,   //  - `forgotPasswordSuccessMessage` - 重設密碼成功訊息
    val isResettingPassword: Boolean = false,           //  - `isResettingPassword` - 是否正在重設密碼
    val showDeleteAllUsersDialog: Boolean = false,      //  - `showDeleteAllUsersDialog` - 是否顯示刪除所有使用者對話框
    val isDeletingAllUsers: Boolean = false,           //  - `isDeletingAllUsers` - 是否正在刪除所有使用者
    val showSoftDeleteDialog: Boolean = false,          //  - `showSoftDeleteDialog` - 是否顯示軟刪除對話框
    val softDeleteAccount: String = "",                //  - `softDeleteAccount` - 軟刪除對話框中的帳號輸入
    val softDeleteError: String? = null,               //  - `softDeleteError` - 軟刪除錯誤訊息
    val softDeleteSuccessMessage: String? = null,       //  - `softDeleteSuccessMessage` - 軟刪除成功訊息
    val isSoftDeleting: Boolean = false,                //  - `isSoftDeleting` - 是否正在執行軟刪除
    val isRestoring: Boolean = false                    //  - `isRestoring` - 是否正在復原帳號
)                                                       // =============================================================

