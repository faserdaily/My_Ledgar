package com.example.my_money.data.repositories

import com.example.my_money.Logger
import com.example.my_money.data.models.User
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.WriteBatch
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
    private val collectionName: String = "users"  // 集合名稱，類型：String

    // 註冊使用者
    // @param account 使用者帳號
    // @param password 密碼（明碼）
    // @return 成功時回傳 User 物件，失敗時丟出例外
    suspend fun registerUser(account: String, password: String): User {
        return try {
            // 1. 檢查帳號是否已存在
            val existing: QuerySnapshot = db.collection(collectionName)  // QuerySnapshot：查詢結果的類型
                .whereEqualTo("account", account)
                .get()
                .await()

            if (!existing.isEmpty) {
                Logger.log("註冊失敗：帳號已存在 [$account]", tag = "UserRepository")
                throw IllegalStateException("帳號已存在")
            }

            // 2. 建立 User 實例並寫入 Firestore（直接儲存明碼）
            val user: User = User(  // User：使用者資料模型類型
                account = account,
                password = password
            )

            val docRef: DocumentReference = db.collection(collectionName)
                .add(user.toMap())
                .await()

            Logger.log("使用者註冊成功 [帳號: $account, ID: ${docRef.id}]", tag = "UserRepository")
            val result: User = user.copy(id = docRef.id)  // User：包含 ID 的完整使用者物件
            result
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
            val querySnapshot: QuerySnapshot = db.collection(collectionName)  // QuerySnapshot：查詢結果的類型
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("登入失敗：帳號不存在 [$account]", tag = "UserRepository")
                null  // 直接返回 null，不需要 return
            } else {
                // 2. 取得使用者資料
                val document: QueryDocumentSnapshot = querySnapshot.documents.first()  // QueryDocumentSnapshot：查詢結果中的單一文件
                val userData: Map<String, Any>? = document.data  // Map<String, Any>?：文件資料，可能為 null
                
                if (userData == null) {
                    null  // 直接返回 null
                } else {
                    val storedPassword: String? = userData["password"] as? String  // String?：密碼字串，可能為 null
                    
                    if (storedPassword == null) {
                        null  // 直接返回 null
                    } else {
                        // 3. 驗證密碼（直接比對明碼）
                        if (password == storedPassword) {
                            // 登入成功
                            Logger.log("登入成功 [帳號: $account]", tag = "UserRepository")
                            User.fromMap(document.id, userData)  // 直接返回，不需要 return
                        } else {
                            Logger.log("登入失敗：密碼錯誤 [帳號: $account]", tag = "UserRepository")
                            null  // 直接返回 null
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.log("登入失敗 [帳號: $account]: ${e.message}", tag = "UserRepository")
            null  // 直接返回 null，不需要 return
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
            val querySnapshot: QuerySnapshot = db.collection(collectionName)  // QuerySnapshot：查詢結果的類型
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("重設密碼失敗：帳號不存在 [$account]", tag = "UserRepository")
                false  // 帳號不存在，直接返回 false
            } else {
                // 2. 取得使用者文件 ID
                val document: QueryDocumentSnapshot = querySnapshot.documents.first()  // QueryDocumentSnapshot：查詢結果中的單一文件
                val userId: String = document.id  // String：文件 ID

                // 3. 更新密碼為 "1111"（明碼）
                db.collection(collectionName)
                    .document(userId)
                    .update("password", "1111")
                    .await()

                Logger.log("密碼重設成功 [帳號: $account]", tag = "UserRepository")
                true  // 成功重設，直接返回 true
            }
        } catch (e: Exception) {
            Logger.log("重設密碼失敗 [帳號: $account]: ${e.message}", tag = "UserRepository")
            false  // 直接返回 false，不需要 return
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
            val querySnapshot: QuerySnapshot = db.collection(collectionName)  // QuerySnapshot：查詢結果的類型
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("沒有使用者需要刪除", tag = "UserRepository")
                0  // 直接返回 0
            } else {
                // 2. 批次刪除所有文件
                val batch: WriteBatch = db.batch()  // WriteBatch：批次寫入操作的類型
                var deleteCount: Int = 0  // Int：刪除計數器
                
                querySnapshot.documents.forEach { document: QueryDocumentSnapshot ->  // QueryDocumentSnapshot：迴圈中的單一文件
                    batch.delete(document.reference)
                    deleteCount++
                }
                
                batch.commit().await()

                Logger.log("成功刪除 $deleteCount 個使用者", tag = "UserRepository")
                deleteCount  // 直接返回 deleteCount，不需要 return
            }
        } catch (e: Exception) {
            Logger.log("刪除所有使用者失敗: ${e.message}", tag = "UserRepository")
            0  // 直接返回 0，不需要 return
        }
    }
}

