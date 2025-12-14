package com.example.my_money.ui.register

// ============================================================================
// RegisterUiState
// ============================================================================
// 註冊頁面的 UI 狀態管理
// 設計原理：
// 1. 管理表單輸入狀態和驗證錯誤
// 2. 管理加載、成功、錯誤狀態
// 3. 提供字段級驗證錯誤信息
// ============================================================================
import com.example.my_money.data.models.PasswordType

data class RegisterUiState(
    // 表單輸入
    val account: String = "",                           // 帳號
    val password: String = "",                          // 密碼
    val confirmPassword: String = "",                   // 確認密碼
    val passwordType: PasswordType = PasswordType.PLAIN, // 密碼類型（明碼或暗碼）
    
    // 操作狀態
    val isLoading: Boolean = false,                     // 是否正在註冊
    
    // 錯誤和成功消息
    val error: String? = null,                          // 全局錯誤消息
    val successMessage: String? = null,                 // 成功消息
    
    // 表單驗證錯誤
    val accountError: String? = null,                   // 帳號錯誤
    val passwordError: String? = null,                  // 密碼錯誤
    val confirmPasswordError: String? = null,           // 確認密碼錯誤
    
    // 註冊成功標誌
    val registrationSuccess: Boolean = false            // 註冊是否成功
)

