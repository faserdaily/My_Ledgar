package com.example.my_money.ui.register

// ============================================================================
// UI 狀態資料類別 (RegisterUiState)
// ============================================================================
// 登入註冊畫面的輸入狀態與請求狀態。
// 設計原理：
// 1. 使用不可變 data class，確保 state 更新時 Compose 可以偵測差異
// 2. 包含 loading/error/success 等欄位，方便 UI 顯示對應狀態
// ============================================================================
data class RegisterUiState(
    val account: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registrationSuccess: Boolean = false
)

