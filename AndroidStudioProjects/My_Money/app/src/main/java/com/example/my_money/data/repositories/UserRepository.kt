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

        val result = user.copy(id = docRef.id)
        return result
    }

    // 重設密碼
    // 功能：將指定帳號的密碼重設為 "1111"
    // 原理：
    // 1. 查找帳號是否存在
    // 2. 如果存在，將密碼雜湊更新為 "1111" 的雜湊值
    // 3. 如果不存在，返回 false
    // 參數：
    //   - account: 使用者帳號
    // 返回：
    //   - Boolean: 成功時返回 true，帳號不存在時返回 false
    suspend fun resetPassword(account: String): Boolean {
        // 1. 查找帳號是否存在
        val querySnapshot = db.collection(collectionName)
            .whereEqualTo("account", account)
            .limit(1)
            .get()
            .await()

        if (querySnapshot.isEmpty) {
            return false // 帳號不存在
        }

        // 2. 取得使用者文件 ID
        val document = querySnapshot.documents.first()
        val userId = document.id

        // 3. 產生新密碼雜湊（"1111"）
        val newPasswordHash = hashPassword("1111")

        // 4. 更新密碼
        db.collection(collectionName)
            .document(userId)
            .update("passwordHash", newPasswordHash)
            .await()

        return true // 成功重設
    }

    // 密碼雜湊，目前採用 SHA-256
    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashedBytes = digest.digest(password.toByteArray())
        val result = hashedBytes.joinToString("") { "%02x".format(it).lowercase(Locale.US) }
        return result
    }
}

