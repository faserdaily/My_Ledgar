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
        Logger.log("【資料層】Repository.loginUser 開始執行", tag = "LoginFlow_UserRepository")
        Logger.log("【資料層】接收參數 - 帳號: \"$account\", 密碼長度: ${password.length}", tag = "LoginFlow_UserRepository")
        
        return try {
            // 驗證格式（失敗時返回 null）
            Logger.log("【資料層】開始驗證帳號和密碼格式...", tag = "LoginFlow_UserRepository")
            if (!validateAccountAndPassword(
                    account = account,
                    password = password,
                    operation = "登入",
                    onValidationFailed = { _: String -> }
                )
            ) {
                Logger.log("【資料層】格式驗證失敗，返回 null", tag = "LoginFlow_UserRepository")
                return null
            }
            Logger.log("【資料層】格式驗證通過", tag = "LoginFlow_UserRepository")

            // 查詢帳號是否存在
            Logger.log("【資料層】準備查詢 Firestore - Collection: \"$collectionName\", 查詢條件: account = \"$account\"", tag = "LoginFlow_UserRepository")
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()
            Logger.log("【資料層】Firestore 查詢完成 - 找到 ${querySnapshot.size()} 筆資料", tag = "LoginFlow_UserRepository")

            if (querySnapshot.isEmpty) {
                Logger.log("【資料層】查詢結果為空：帳號不存在 - \"$account\"", tag = "LoginFlow_UserRepository")
                Logger.log("【資料層】返回 null", tag = "LoginFlow_UserRepository")
                null
            } else {
                val document: QueryDocumentSnapshot = querySnapshot.documents.first() as QueryDocumentSnapshot
                Logger.log("【資料層】取得文件 - ID: \"${document.id}\"", tag = "LoginFlow_UserRepository")
                
                val userData: Map<String, Any>? = document.data
                Logger.log("【資料層】文件資料: ${if (userData != null) "存在 (${userData.keys})" else "null"}", tag = "LoginFlow_UserRepository")
                
                if (userData == null) {
                    Logger.log("【資料層】文件資料為 null，返回 null", tag = "LoginFlow_UserRepository")
                    null
                } else {
                    val storedPassword: String? = userData["password"] as? String
                    Logger.log("【資料層】從資料庫取得密碼: ${if (storedPassword != null) "存在 (長度: ${storedPassword.length})" else "null"}", tag = "LoginFlow_UserRepository")
                    
                    if (storedPassword == null) {
                        Logger.log("【資料層】資料庫中沒有密碼欄位，返回 null", tag = "LoginFlow_UserRepository")
                        null
                    } else {
                        // 驗證密碼（直接比對明碼）
                        Logger.log("【資料層】開始比對密碼 - 輸入密碼長度: ${password.length}, 資料庫密碼長度: ${storedPassword.length}", tag = "LoginFlow_UserRepository")
                        if (password == storedPassword) {
                            Logger.log("【資料層】密碼比對成功！", tag = "LoginFlow_UserRepository")
                            val user: User = User.fromMap(document.id, userData)
                            Logger.log("【資料層】建立 User 物件 - ID: \"${user.id}\", 帳號: \"${user.account}\"", tag = "LoginFlow_UserRepository")
                            Logger.log("【資料層】返回 User 物件", tag = "LoginFlow_UserRepository")
                            user
                        } else {
                            Logger.log("【資料層】密碼比對失敗：輸入密碼與資料庫密碼不符", tag = "LoginFlow_UserRepository")
                            Logger.log("【資料層】返回 null", tag = "LoginFlow_UserRepository")
                            null
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Logger.log("【資料層】登入發生異常: ${e.javaClass.simpleName} - ${e.message}", tag = "LoginFlow_UserRepository")
            Logger.log("【資料層】異常堆疊: ${e.stackTraceToString()}", tag = "LoginFlow_UserRepository")
            Logger.log("【資料層】返回 null", tag = "LoginFlow_UserRepository")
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
        Logger.log("【資料層】Repository.deleteAllUsers 開始執行", tag = "LoginFlow_UserRepository")
        
        return try {
            Logger.log("【資料層】準備查詢 Firestore - Collection: \"$collectionName\"，取得所有使用者", tag = "LoginFlow_UserRepository")
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .get()
                .await()
            Logger.log("【資料層】Firestore 查詢完成 - 找到 ${querySnapshot.size()} 筆資料", tag = "LoginFlow_UserRepository")

            if (querySnapshot.isEmpty) {
                Logger.log("【資料層】查詢結果為空：沒有使用者需要刪除", tag = "LoginFlow_UserRepository")
                Logger.log("【資料層】返回 0", tag = "LoginFlow_UserRepository")
                0
            } else {
                Logger.log("【資料層】準備建立批次刪除操作 - 需要刪除 ${querySnapshot.size()} 個使用者", tag = "LoginFlow_UserRepository")
                val batch: WriteBatch = db.batch()  // WriteBatch：批次寫入操作，用於一次性刪除多個文件
                var deleteCount: Int = 0  // Int：已刪除的文件數量計數器
                
                val documents: List<DocumentSnapshot> = querySnapshot.documents  // List<DocumentSnapshot>：查詢結果中的所有文件列表
                Logger.log("【資料層】開始遍歷文件，加入批次刪除操作...", tag = "LoginFlow_UserRepository")
                documents.forEach { document: DocumentSnapshot ->  // DocumentSnapshot：單一文件快照，包含文件 ID 和資料
                    val documentReference: DocumentReference = document.reference  // DocumentReference：文件的參考，用於刪除操作
                    Logger.log("【資料層】加入刪除操作 - 文件 ID: \"${document.id}\"", tag = "LoginFlow_UserRepository")
                    batch.delete(documentReference)
                    deleteCount++
                }
                Logger.log("【資料層】批次刪除操作準備完成 - 共 $deleteCount 個刪除操作", tag = "LoginFlow_UserRepository")
                
                Logger.log("【資料層】執行批次提交（commit）...", tag = "LoginFlow_UserRepository")
                batch.commit().await()
                Logger.log("【資料層】批次提交成功！成功刪除 $deleteCount 個使用者", tag = "LoginFlow_UserRepository")
                Logger.log("【資料層】返回刪除數量: $deleteCount", tag = "LoginFlow_UserRepository")
                deleteCount
            }
        } catch (e: Exception) {
            Logger.log("【資料層】刪除所有使用者發生異常: ${e.javaClass.simpleName} - ${e.message}", tag = "LoginFlow_UserRepository")
            Logger.log("【資料層】異常堆疊: ${e.stackTraceToString()}", tag = "LoginFlow_UserRepository")
            Logger.log("【資料層】返回 0", tag = "LoginFlow_UserRepository")
            0
        }
    }
}

