package com.example.my_money.utils

import java.security.MessageDigest

// ============================================================================
// 密碼工具類 (PasswordUtils)
// ============================================================================
// 提供密碼雜湊和驗證功能
// ============================================================================
object PasswordUtils {
    /**
     * 雜湊密碼（SHA-256）
     * 
     * @param password 原始密碼（明碼）
     * @return 雜湊後的密碼（暗碼）
     */
    fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }
    
    /**
     * 驗證密碼
     * 
     * @param inputPassword 使用者輸入的密碼（明碼）
     * @param storedPassword 資料庫中儲存的密碼（可能是明碼或暗碼）
     * @param passwordType 密碼類型（明碼或暗碼）
     * @return 驗證是否通過
     */
    fun verifyPassword(
        inputPassword: String,
        storedPassword: String,
        passwordType: com.example.my_money.data.models.PasswordType
    ): Boolean {
        return when (passwordType) {
            com.example.my_money.data.models.PasswordType.PLAIN -> {
                // 明碼：直接比對
                inputPassword == storedPassword
            }
            com.example.my_money.data.models.PasswordType.ENCRYPTED -> {
                // 暗碼：雜湊後比對
                hashPassword(inputPassword) == storedPassword
            }
        }
    }
}


