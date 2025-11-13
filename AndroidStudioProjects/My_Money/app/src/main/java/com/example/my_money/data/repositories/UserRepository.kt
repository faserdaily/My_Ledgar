package com.example.my_money.data.repositories

import com.example.my_money.Logger
import com.example.my_money.data.models.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// ============================================================================
// 使用者資料 Repository (UserRepository)
// ============================================================================
// 提供註冊、登入相關的 Firestore 操作。
// 設計原理：
// 1. 集中管理 users 集合的 CRUD，避免在 ViewModel 中直接操作 Firestore
// 2. 註冊時先檢查帳號是否存在，維持唯一性
// 3. 密碼以明碼儲存，方便 debug（僅用於開發/專題展示）
// ============================================================================
class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collectionName = "users"

    // 註冊使用者
    // @param account 使用者帳號
    // @param password 密碼（明碼）
    // @return 成功時回傳 User 物件，失敗時丟出例外
    suspend fun registerUser(account: String, password: String): User {
        return try {
            // 1. 檢查帳號是否已存在
            val existing = db.collection(collectionName)
                .whereEqualTo("account", account)
                .get()
                .await()

            if (!existing.isEmpty) {
                Logger.log("註冊失敗：帳號已存在 [$account]", tag = "UserRepository")
                throw IllegalStateException("帳號已存在")
            }

            // 2. 建立 User 實例並寫入 Firestore（直接儲存明碼）
            val user = User(
                account = account,
                password = password
            )

            val docRef = db.collection(collectionName)
                .add(user.toMap())
                .await()

            Logger.log("使用者註冊成功 [帳號: $account, ID: ${docRef.id}]", tag = "UserRepository")
            val result = user.copy(id = docRef.id)
            return result
        } catch (e: IllegalStateException) {
            // 重新拋出業務邏輯異常（帳號已存在）
            throw e
        } catch (e: Exception) {
            Logger.log("註冊使用者失敗 [帳號: $account]: ${e.message}", tag = "UserRepository")
            throw e
        }
    }

    // 登入使用者
    // @param account 使用者帳號
    // @param password 密碼（明碼）
    // @return 成功時回傳 User 物件，失敗時回傳 null
    suspend fun loginUser(account: String, password: String): User? {
        return try {
            // 1. 查詢帳號是否存在
            val querySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("登入失敗：帳號不存在 [$account]", tag = "UserRepository")
                return null
            }

            // 2. 取得使用者資料
            val document = querySnapshot.documents.first()
            val userData = document.data ?: return null
            val storedPassword = userData["password"] as? String ?: return null

            // 3. 驗證密碼（直接比對明碼）
            if (password == storedPassword) {
                // 登入成功
                Logger.log("登入成功 [帳號: $account]", tag = "UserRepository")
                return User.fromMap(document.id, userData)
            } else {
                Logger.log("登入失敗：密碼錯誤 [帳號: $account]", tag = "UserRepository")
                return null
            }
        } catch (e: Exception) {
            Logger.log("登入失敗 [帳號: $account]: ${e.message}", tag = "UserRepository")
            return null
        }
    }

    // 重設密碼
    // 功能：將指定帳號的密碼重設為 "1111"
    // 原理：
    // 1. 查找帳號是否存在
    // 2. 如果存在，將密碼更新為 "1111"（明碼）
    // 3. 如果不存在，返回 false
    // 參數：
    //   - account: 使用者帳號
    // 返回：
    //   - Boolean: 成功時返回 true，帳號不存在時返回 false
    suspend fun resetPassword(account: String): Boolean {
        return try {
            // 1. 查找帳號是否存在
            val querySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("重設密碼失敗：帳號不存在 [$account]", tag = "UserRepository")
                return false // 帳號不存在
            }

            // 2. 取得使用者文件 ID
            val document = querySnapshot.documents.first()
            val userId = document.id

            // 3. 更新密碼為 "1111"（明碼）
            db.collection(collectionName)
                .document(userId)
                .update("password", "1111")
                .await()

            Logger.log("密碼重設成功 [帳號: $account]", tag = "UserRepository")
            return true // 成功重設
        } catch (e: Exception) {
            Logger.log("重設密碼失敗 [帳號: $account]: ${e.message}", tag = "UserRepository")
            return false
        }
    }

    // 刪除所有使用者
    // 功能：刪除 Firestore 中 users 集合的所有文件
    // 原理：
    // 1. 查詢所有使用者文件
    // 2. 批次刪除所有文件
    // 3. 返回刪除的數量
    // 返回：
    //   - Int: 成功刪除的使用者數量，失敗時返回 0
    suspend fun deleteAllUsers(): Int {
        return try {
            // 1. 查詢所有使用者文件
            val querySnapshot = db.collection(collectionName)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("沒有使用者需要刪除", tag = "UserRepository")
                return 0
            }

            // 2. 批次刪除所有文件
            val batch = db.batch()
            var deleteCount = 0
            
            querySnapshot.documents.forEach { document ->
                batch.delete(document.reference)
                deleteCount++
            }
            
            batch.commit().await()

            Logger.log("成功刪除 $deleteCount 個使用者", tag = "UserRepository")
            return deleteCount
        } catch (e: Exception) {
            Logger.log("刪除所有使用者失敗: ${e.message}", tag = "UserRepository")
            return 0
        }
    }
}

