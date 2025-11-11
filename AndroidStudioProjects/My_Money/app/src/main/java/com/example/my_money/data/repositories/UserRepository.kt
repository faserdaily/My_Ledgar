package com.example.my_money.data.repositories

import com.example.my_money.data.models.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.Locale

// ============================================================================
// 使用者資料 Repository (UserRepository)
// ============================================================================
// 提供註冊相關的 Firestore 操作。
// 設計原理：
// 1. 集中管理 users 集合的 CRUD，避免在 ViewModel 中直接操作 Firestore
// 2. 註冊時先檢查帳號是否存在，維持唯一性
// 3. 密碼採 SHA-256 進行雜湊後儲存，避免明碼落地
// ============================================================================
class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collectionName = "users"

    // 註冊使用者
    // @param account 使用者帳號
    // @param password 明碼密碼（會在此轉為雜湊）
    // @return 成功時回傳 User 物件，失敗時丟出例外
    suspend fun registerUser(account: String, password: String): User {
        // 1. 檢查帳號是否已存在
        val existing = db.collection(collectionName)
            .whereEqualTo("account", account)
            .get()
            .await()

        if (!existing.isEmpty) {
            throw IllegalStateException("帳號已存在")
        }

        // 2. 產生密碼雜湊
        val passwordHash = hashPassword(password)

        // 3. 建立 User 實例並寫入 Firestore
        val user = User(
            account = account,
            passwordHash = passwordHash
        )

        val docRef = db.collection(collectionName)
            .add(user.toMap())
            .await()

        return user.copy(id = docRef.id)
    }

    // 密碼雜湊，目前採用 SHA-256
    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashedBytes = digest.digest(password.toByteArray())
        return hashedBytes.joinToString("") { "%02x".format(it).lowercase(Locale.US) }
    }
}

