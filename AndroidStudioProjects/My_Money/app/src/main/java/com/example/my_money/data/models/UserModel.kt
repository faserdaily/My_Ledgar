package com.example.my_money.data.models

// ============================================================================
// 使用者資料模型 (User)
// ============================================================================
// 用於儲存在 Firestore 的註冊使用者資料
// 注意：password 以明碼儲存，僅用於開發/專題展示
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class User(
    val id: String? = null,                 // 使用者唯一識別碼（Firestore 文件 ID）
    val account: String,                    // 使用者帳號（登入時使用，軟刪除時會改為 "del_" + 原帳號）
    val password: String                    // 使用者密碼（明碼儲存，僅用於開發/專題展示，生產環境應使用加密或 Firebase Auth）
) {
    // 轉換為 Firestore Map 格式
    fun toMap(): Map<String, Any> = mapOf(
        "account" to account,
        "password" to password
    )

    companion object {
        // 從 Firestore Map 重建 User 物件
        fun fromMap(id: String, data: Map<String, Any>): User {
            return User(
                id = id,
                account = data["account"] as? String ?: "",
                password = data["password"] as? String ?: ""
            )
        }
    }
}

