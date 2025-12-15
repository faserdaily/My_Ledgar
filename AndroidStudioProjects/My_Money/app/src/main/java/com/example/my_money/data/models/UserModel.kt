package com.example.my_money.data.models

// ============================================================================
// 密碼類型 Enum (PasswordType)
// ============================================================================
// 定義密碼儲存方式：明碼或暗碼（雜湊）
// 設計原理：
// - PLAIN：明碼儲存，用於開發/展示用途
// - ENCRYPTED：使用 SHA-256 雜湊後儲存，提高安全性
// - 兩種方式可以並存，不同使用者可以使用不同的密碼類型
// ============================================================================
enum class PasswordType {
    PLAIN,      // 明碼：直接儲存原始密碼（用於開發/展示）
    ENCRYPTED   // 暗碼：使用 SHA-256 雜湊後儲存（提高安全性）
}

// ============================================================================
// 使用者資料模型 (User)
// ============================================================================
// 用於儲存在 Firestore 的註冊使用者資料
// 支援明碼和暗碼兩種密碼儲存方式
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class User(
    val id: String? = null,                                 // 使用者唯一識別碼（Firestore 文件 ID）
    val account: String,                                    // 使用者帳號（登入時使用，軟刪除時會改為 "del_" + 原帳號）
    val password: String,                                   // 使用者密碼（可能是明碼或暗碼，取決於 passwordType）
    val passwordType: PasswordType = PasswordType.PLAIN     // 密碼類型（預設為明碼，向後相容）
) {
    // 轉換為 Firestore Map 格式
    fun toMap(): Map<String, Any> = mapOf(
        "account" to account,
        "password" to password,
        "passwordType" to passwordType.name                 // 儲存類型名稱（"PLAIN" 或 "ENCRYPTED"）
    )

    companion object {
        // 從 Firestore Map 重建 User 物件
        fun fromMap(id: String, data: Map<String, Any>): User {
            // 向後相容：如果沒有 passwordType 欄位，預設為明碼
            val passwordTypeStr = data["passwordType"] as? String ?: "PLAIN"
            val passwordType = try {
                PasswordType.valueOf(passwordTypeStr)
            } catch (e: IllegalArgumentException) {
                PasswordType.PLAIN  // 如果格式錯誤，預設為明碼
            }
            
            return User(
                id = id,
                account = data["account"] as? String ?: "",
                password = data["password"] as? String ?: "",
                passwordType = passwordType
            )
        }
    }
}

