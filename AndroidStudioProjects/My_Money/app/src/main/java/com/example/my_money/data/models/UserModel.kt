package com.example.my_money.data.models

// ============================================================================
// 使用者資料模型 (User)
// ============================================================================
// 用於儲存在 Firestore 的註冊使用者資料。
// 設計原理：
// 1. 僅保存必要欄位 account/passwordHash，可依需求擴充 displayName 等
// 2. passwordHash 應為經過雜湊的密碼字串，不以明碼儲存
// 3. createdAt 可用於追蹤註冊時間（伺服器時間戳記改在 Repository 寫入）
// ============================================================================
data class User(
    val id: String? = null,           // Firestore 文件 ID
    val account: String,              // 使用者帳號（如 email 或自訂帳號）
    val passwordHash: String          // 密碼雜湊值
) {
    // 將 User 物件轉換為 Firestore 可接受的 Map
    fun toMap(): Map<String, Any> = mapOf(
        "account" to account,
        "passwordHash" to passwordHash
    )

    companion object {
        // 從 Firestore 文件重建 User 物件
        fun fromMap(id: String, data: Map<String, Any>): User {
            val user = User(
                id = id,
                account = data["account"] as? String ?: "",
                passwordHash = data["passwordHash"] as? String ?: ""
            )
            return user
        }
    }
}

