package com.example.my_money.data.models

// ============================================================================
// GoogleSignInResult
// ============================================================================
// Google Sign-In 的結果封裝
// 用途：統一管理 Google Sign-In 的成功、失敗、加載狀態
// ============================================================================
sealed class GoogleSignInResult {
    // 登入成功：包含用戶 ID、郵箱、顯示名稱
    data class Success(
        val userId: String,      // Firebase 用戶 ID
        val email: String,       // 用戶郵箱
        val displayName: String  // 用戶顯示名稱
    ) : GoogleSignInResult()

    // 登入失敗：包含錯誤訊息
    data class Error(val message: String) : GoogleSignInResult()

    // 加載中
    object Loading : GoogleSignInResult()
}
