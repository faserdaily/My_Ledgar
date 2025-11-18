package com.example.my_money.data.repositories

import com.example.my_money.Logger
import com.example.my_money.data.models.User
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.tasks.await

// ============================================================================
// 使用者資料 Repository (UserRepository)
// ============================================================================
// 提供註冊、登入相關的 Firestore 操作
// 注意：密碼以明碼儲存，僅用於開發/專題展示
// ============================================================================
//** registerUser()         - 註冊使用者（檢查帳號唯一性、驗證格式）
//** loginUser()            - 登入驗證（比對帳號和密碼、驗證格式）
//** resetPassword()       - 重設密碼為 "1111"
//** deleteAllUsers()      - 刪除所有使用者（批次刪除）
// ============================================================================
class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collectionName: String = "users"

    // 驗證帳號格式（待實作：長度、字元限制等）
    private fun validateAccountFormat(account: String): String? {
        // TODO: 實作帳號格式驗證
        return null
    }

    // 驗證密碼格式（待實作：長度、複雜度等）
    private fun validatePasswordFormat(password: String): String? {
        // TODO: 實作密碼格式驗證
        return null
    }

    // 統一驗證帳號和密碼格式（減少重複程式碼）
    private inline fun validateAccountAndPassword(
        account: String,
        password: String,
        operation: String,
        crossinline onValidationFailed: (String) -> Unit
    ): Boolean {
        val accountValidationError: String? = validateAccountFormat(account)
        if (accountValidationError != null) {
            Logger.log("${operation}失敗：帳號格式錯誤 [$account]: $accountValidationError", tag = "UserRepository")
            onValidationFailed("帳號格式錯誤：$accountValidationError")
            return false
        }

        val passwordValidationError: String? = validatePasswordFormat(password)
        if (passwordValidationError != null) {
            Logger.log("${operation}失敗：密碼格式錯誤: $passwordValidationError", tag = "UserRepository")
            onValidationFailed("密碼格式錯誤：$passwordValidationError")
            return false
        }

        return true
    }

    // 註冊使用者（檢查帳號唯一性、驗證格式）
    suspend fun registerUser(account: String, password: String): User {
        return try {
            // 驗證格式（失敗時拋出異常）
            validateAccountAndPassword(
                account = account,
                password = password,
                operation = "註冊",
                onValidationFailed = { errorMessage: String ->
                    throw IllegalArgumentException(errorMessage)
                }
            )

            // 檢查帳號是否已存在
            val existing: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .get()
                .await()

            if (!existing.isEmpty) {
                Logger.log("註冊失敗：帳號已存在 [$account]", tag = "UserRepository")
                throw IllegalStateException("帳號已存在")
            }

            // 建立 User 並寫入 Firestore
            val user: User = User(account = account, password = password)
            val docRef: DocumentReference = db.collection(collectionName)
                .add(user.toMap())
                .await()

            Logger.log("使用者註冊成功 [帳號: $account, ID: ${docRef.id}]", tag = "UserRepository")
            user.copy(id = docRef.id)
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: Exception) {
            Logger.log("註冊使用者失敗 [帳號: $account]: ${e.message}", tag = "UserRepository")
            throw e
        }
    }

    // 登入使用者（比對帳號和密碼、驗證格式）
    suspend fun loginUser(account: String, password: String): User? {
        return try {
            // 驗證格式（失敗時返回 null）
            if (!validateAccountAndPassword(
                    account = account,
                    password = password,
                    operation = "登入",
                    onValidationFailed = { _: String -> }
                )
            ) {
                return null
            }

            // 查詢帳號是否存在
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("登入失敗：帳號不存在 [$account]", tag = "UserRepository")
                null
            } else {
                val document: QueryDocumentSnapshot = querySnapshot.documents.first() as QueryDocumentSnapshot
                val userData: Map<String, Any>? = document.data
                
                if (userData == null) {
                    null
                } else {
                    val storedPassword: String? = userData["password"] as? String
                    
                    if (storedPassword == null) {
                        null
                    } else {
                        // 驗證密碼（直接比對明碼）
                        if (password == storedPassword) {
                            Logger.log("登入成功 [帳號: $account]", tag = "UserRepository")
                            User.fromMap(document.id, userData)
                        } else {
                            Logger.log("登入失敗：密碼錯誤 [帳號: $account]", tag = "UserRepository")
                            null
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.log("登入失敗 [帳號: $account]: ${e.message}", tag = "UserRepository")
            null
        }
    }

    // 重設密碼為 "1111"
    suspend fun resetPassword(account: String): Boolean {
        return try {
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("重設密碼失敗：帳號不存在 [$account]", tag = "UserRepository")
                false
            } else {
                val document: QueryDocumentSnapshot = querySnapshot.documents.first() as QueryDocumentSnapshot
                val userId: String = document.id

                db.collection(collectionName)
                    .document(userId)
                    .update("password", "1111")
                    .await()

                Logger.log("密碼重設成功 [帳號: $account]", tag = "UserRepository")
                true
            }
        } catch (e: Exception) {
            Logger.log("重設密碼失敗 [帳號: $account]: ${e.message}", tag = "UserRepository")
            false
        }
    }

    // 刪除所有使用者（批次刪除）
    suspend fun deleteAllUsers(): Int {
        return try {
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Logger.log("沒有使用者需要刪除", tag = "UserRepository")
                0
            } else {
                val batch: WriteBatch = db.batch()  // WriteBatch：批次寫入操作，用於一次性刪除多個文件
                var deleteCount: Int = 0  // Int：已刪除的文件數量計數器
                
                val documents: List<DocumentSnapshot> = querySnapshot.documents  // List<DocumentSnapshot>：查詢結果中的所有文件列表
                documents.forEach { document: DocumentSnapshot ->  // DocumentSnapshot：單一文件快照，包含文件 ID 和資料
                    val documentReference: DocumentReference = document.reference  // DocumentReference：文件的參考，用於刪除操作
                    batch.delete(documentReference)
                    deleteCount++
                }
                
                batch.commit().await()
                Logger.log("成功刪除 $deleteCount 個使用者", tag = "UserRepository")
                deleteCount
            }
        } catch (e: Exception) {
            Logger.log("刪除所有使用者失敗: ${e.message}", tag = "UserRepository")
            0
        }
    }
}

