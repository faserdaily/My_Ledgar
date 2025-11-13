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
// 主要屬性：
//  - `account` - 帳號輸入
//  - `password` - 密碼輸入
//  - `loginError` - 登入錯誤訊息
//  - `isLoggingIn` - 是否正在登入
//  - `showForgotPasswordDialog` - 是否顯示重設密碼對話框
//  - `forgotPasswordAccount` - 重設密碼對話框中的帳號輸入
//  - `forgotPasswordError` - 重設密碼錯誤訊息
//  - `forgotPasswordSuccessMessage` - 重設密碼成功訊息
//  - `isResettingPassword` - 是否正在重設密碼
//  - `showDeleteAllUsersDialog` - 是否顯示刪除所有使用者對話框
//  - `isDeletingAllUsers` - 是否正在刪除所有使用者
// ============================================================================
data class LoginUiState(
    val account: String = "",
    val password: String = "",
    val loginError: String? = null, // 登入錯誤訊息
    val isLoggingIn: Boolean = false, // 是否正在登入
    val showForgotPasswordDialog: Boolean = false, // 是否顯示重設密碼對話框
    val forgotPasswordAccount: String = "", // 重設密碼對話框中的帳號輸入
    val forgotPasswordError: String? = null, // 重設密碼錯誤訊息
    val forgotPasswordSuccessMessage: String? = null, // 重設密碼成功訊息
    val isResettingPassword: Boolean = false, // 是否正在重設密碼
    val showDeleteAllUsersDialog: Boolean = false, // 是否顯示刪除所有使用者對話框
    val isDeletingAllUsers: Boolean = false // 是否正在刪除所有使用者
)

