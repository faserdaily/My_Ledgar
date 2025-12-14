package com.example.my_money.data.repositories

import com.example.my_money.data.models.User
import com.example.my_money.data.models.PasswordType
import com.example.my_money.utils.PasswordUtils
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
// 軟刪除機制：將帳號名稱改為 "del_" + 原帳號，保留交易記錄、可復原帳號
// 硬刪除機制：完全刪除帳號及其所有相關數據
// ============================================================================
//** registerUser()         - 註冊使用者（檢查帳號唯一性、驗證格式、檢查已刪除帳號）
//** loginUser()            - 登入驗證（同時查詢原帳號和 del_ 前綴帳號，檢查是否已刪除）
//** resetPassword()        - 重設密碼為 "1111"
//** deleteAllUsers()       - 軟刪除所有使用者（改帳號名稱為 "del_" + 原帳號，保留數據）
//** hardDeleteAllUsers()   - 硬刪除所有使用者（完全刪除帳號和相關數據，用於首頁清空）
//** restoreUser()          - 復原已刪除的使用者帳號（移除 "del_" 前綴）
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
            onValidationFailed("帳號格式錯誤：$accountValidationError")
            return false
        }

        val passwordValidationError: String? = validatePasswordFormat(password)
        if (passwordValidationError != null) {
            onValidationFailed("密碼格式錯誤：$passwordValidationError")
            return false
        }

        return true
    }

    // 註冊使用者（檢查帳號唯一性、驗證格式、檢查已刪除帳號）
    // 向後相容：預設使用明碼
    suspend fun registerUser(account: String, password: String): User {
        return registerUser(account, password, PasswordType.PLAIN)
    }
    
    // 註冊使用者（支援指定密碼類型）
    suspend fun registerUser(account: String, password: String, passwordType: PasswordType): User {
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
                throw IllegalStateException("帳號已存在")
            }
            
            // 檢查帳號是否已被軟刪除（del_ 前綴）
            val deletedAccount: String = "del_$account"
            val deletedExisting: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", deletedAccount)
                .get()
                .await()
            
            if (!deletedExisting.isEmpty) {
                throw IllegalStateException("帳號已被刪除，無法重新註冊")
            }

            // 根據密碼類型處理密碼
            val passwordToStore: String = when (passwordType) {
                PasswordType.PLAIN -> {
                    // 明碼：直接儲存
                    password
                }
                PasswordType.ENCRYPTED -> {
                    // 暗碼：雜湊後儲存
                    PasswordUtils.hashPassword(password)
                }
            }

            // 建立 User 並寫入 Firestore
            val user: User = User(
                account = account,
                password = passwordToStore,
                passwordType = passwordType
            )
            val docRef: DocumentReference = db.collection(collectionName)
                .add(user.toMap())
                .await()

            user.copy(id = docRef.id)
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }

    // 登入使用者（同時查詢原帳號和 del_ 前綴帳號，檢查是否已刪除）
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

            // 查詢帳號是否存在（先查詢原帳號）
            var querySnapshot: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

            // 如果原帳號不存在，查詢已刪除的帳號（del_ 前綴）
            if (querySnapshot.isEmpty) {
                val deletedAccount: String = "del_$account"
                querySnapshot = db.collection(collectionName)
                    .whereEqualTo("account", deletedAccount)
                    .limit(1)
                    .get()
                    .await()
                
                if (querySnapshot.isEmpty) {
                    return null
                } else {
                    // 找到已刪除的帳號
                    return null
                }
            }

            // 處理查詢到的帳號
            val document: QueryDocumentSnapshot = querySnapshot.documents.first() as QueryDocumentSnapshot
            
            val userData: Map<String, Any>? = document.data
            
            if (userData == null) {
                null
            } else {
                val storedPassword: String? = userData["password"] as? String
                
                if (storedPassword == null) {
                    null
                } else {
                    // 取得密碼類型（向後相容：如果沒有該欄位，預設為明碼）
                    val passwordTypeStr = userData["passwordType"] as? String ?: "PLAIN"
                    val passwordType = try {
                        PasswordType.valueOf(passwordTypeStr)
                    } catch (e: IllegalArgumentException) {
                        PasswordType.PLAIN  // 如果格式錯誤，預設為明碼
                    }
                    
                    // 根據密碼類型驗證密碼
                    val isValid = PasswordUtils.verifyPassword(
                        inputPassword = password,
                        storedPassword = storedPassword,
                        passwordType = passwordType
                    )
                    
                    if (isValid) {
                        val user: User = User.fromMap(document.id, userData)
                        android.util.Log.d("UserRepository", "登入成功 - document.id: ${document.id}, user.id: ${user.id}, passwordType: ${passwordType}")
                        user
                    } else {
                        null
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    // 重設密碼為 "1111"（保留原有的密碼類型）
    suspend fun resetPassword(account: String): Boolean {
        return try {
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                false
            } else {
                val document: QueryDocumentSnapshot = querySnapshot.documents.first() as QueryDocumentSnapshot
                val userId: String = document.id
                val userData: Map<String, Any>? = document.data
                
                // 取得原有的密碼類型（向後相容：如果沒有該欄位，預設為明碼）
                val passwordTypeStr = userData?.get("passwordType") as? String ?: "PLAIN"
                val passwordType = try {
                    PasswordType.valueOf(passwordTypeStr)
                } catch (e: IllegalArgumentException) {
                    PasswordType.PLAIN  // 如果格式錯誤，預設為明碼
                }
                
                // 根據密碼類型處理新密碼
                val newPassword: String = when (passwordType) {
                    PasswordType.PLAIN -> {
                        // 明碼：直接儲存 "1111"
                        "1111"
                    }
                    PasswordType.ENCRYPTED -> {
                        // 暗碼：雜湊後儲存
                        PasswordUtils.hashPassword("1111")
                    }
                }
                
                // 更新密碼（保留原有的密碼類型）
                db.collection(collectionName)
                    .document(userId)
                    .update("password", newPassword)
                    .await()

                true
            }
        } catch (e: Exception) {
            false
        }
    }

    // 軟刪除所有使用者（改帳號名稱為 "del_" + 原帳號，保留數據）
    suspend fun deleteAllUsers(): Int {
        
        return try {
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                0
            } else {
                val batch: WriteBatch = db.batch()
                var deleteCount: Int = 0
                
                val documents: List<DocumentSnapshot> = querySnapshot.documents
                documents.forEach { document: DocumentSnapshot ->
                    val userData: Map<String, Any>? = document.data
                    if (userData != null) {
                        val originalAccount: String = userData["account"] as? String ?: ""
                        // 跳過已刪除的帳號（已有 del_ 前綴）
                        if (!originalAccount.startsWith("del_")) {
                            val deletedAccount: String = "del_$originalAccount"  // 帳號前綴加上 "del_"
                            
                            // 建立軟刪除的 User 物件
                            val deletedUser: User = User.fromMap(document.id, userData).copy(
                                account = deletedAccount
                            )
                            
                            val documentReference: DocumentReference = document.reference
                            batch.set(documentReference, deletedUser.toMap())
                            deleteCount++
                        }
                    }
                }
                
                batch.commit().await()
                deleteCount
            }
        } catch (e: Exception) {
            0
        }
    }
    
    // 硬刪除所有使用者（完全刪除帳號和相關數據，用於首頁清空）
    suspend fun hardDeleteAllUsers(): Int {
        return try {
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                0
            } else {
                val batch: WriteBatch = db.batch()
                var deleteCount: Int = 0
                
                val documents: List<DocumentSnapshot> = querySnapshot.documents
                documents.forEach { document: DocumentSnapshot ->
                    val documentReference: DocumentReference = document.reference
                    batch.delete(documentReference)
                    deleteCount++
                }
                
                batch.commit().await()
                deleteCount
            }
        } catch (e: Exception) {
            0
        }
    }
    
    // 軟刪除單一使用者（改帳號名稱為 "del_" + 原帳號，保留數據）
    suspend fun softDeleteUser(account: String): Boolean {
        return try {
            // 查詢該帳號
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()
            
            if (querySnapshot.isEmpty) {
                false
            } else {
                val document: QueryDocumentSnapshot = querySnapshot.documents.first() as QueryDocumentSnapshot
                val userData: Map<String, Any>? = document.data
                
                if (userData == null) {
                    false
                } else {
                    val originalAccount: String = userData["account"] as? String ?: ""
                    
                    // 檢查是否已被軟刪除
                    if (originalAccount.startsWith("del_")) {
                        false  // 已經被軟刪除
                    } else {
                        // 建立軟刪除的 User 物件
                        val deletedAccount: String = "del_$originalAccount"
                        val deletedUser: User = User.fromMap(document.id, userData).copy(
                            account = deletedAccount
                        )
                        
                        db.collection(collectionName)
                            .document(document.id)
                            .set(deletedUser.toMap())
                            .await()
                        
                        true
                    }
                }
            }
        } catch (e: Exception) {
            false
        }
    }
    
    // 復原已刪除的使用者帳號（移除 "del_" 前綴）
    suspend fun restoreUser(deletedAccount: String): Boolean {
        return try {
            // 查詢已刪除的帳號（支援帶或不帶 del_ 前綴）
            val accountToQuery: String = if (deletedAccount.startsWith("del_")) {
                deletedAccount
            } else {
                "del_$deletedAccount"
            }
            
            val querySnapshot: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", accountToQuery)
                .limit(1)
                .get()
                .await()
            
            if (querySnapshot.isEmpty) {
                false
            } else {
                val document: QueryDocumentSnapshot = querySnapshot.documents.first() as QueryDocumentSnapshot
                val userData: Map<String, Any>? = document.data
                
                if (userData == null) {
                    false
                } else {
                    // 移除 "del_" 前綴，恢復原帳號名稱
                    val restoredAccount: String = accountToQuery.substring(4)  // 移除前 4 個字元 "del_"
                    
                    // 建立復原的 User 物件
                    val restoredUser: User = User.fromMap(document.id, userData).copy(
                        account = restoredAccount
                    )
                    
                    db.collection(collectionName)
                        .document(document.id)
                        .set(restoredUser.toMap())
                        .await()
                    
                    true
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    // ========================================================================
    // 創建或更新使用者（用於 Google Sign-In）
    // ========================================================================
    // 用途：Google Sign-In 登入時，如果用戶已存在則更新，否則創建
    // 參數：user - User 物件（包含 id、account、password）
    // 返回：Boolean - 操作是否成功
    // ========================================================================
    suspend fun createOrUpdateUser(user: User): Boolean {
        return try {
            if (user.id.isNullOrBlank()) {
                // 如果沒有 ID，則創建新用戶
                val docRef: DocumentReference = db.collection(collectionName)
                    .add(user.toMap())
                    .await()
                true
            } else {
                // 如果有 ID，則更新現有用戶
                db.collection(collectionName)
                    .document(user.id)
                    .set(user.toMap())
                    .await()
                true
            }
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "createOrUpdateUser 失敗", e)
            false
        }
    }
}

