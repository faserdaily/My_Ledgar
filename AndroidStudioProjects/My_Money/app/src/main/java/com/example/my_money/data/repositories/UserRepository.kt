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

class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collectionName: String = "users"

    private fun validateAccountFormat(account: String): String? {

        return null
    }

    private fun validatePasswordFormat(password: String): String? {

        return null
    }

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

    suspend fun registerUser(account: String, password: String): User {
        return registerUser(account, password, PasswordType.PLAIN)
    }

    suspend fun registerUser(account: String, password: String, passwordType: PasswordType): User {
        return try {

            validateAccountAndPassword(
                account = account,
                password = password,
                operation = "註冊",
                onValidationFailed = { errorMessage: String ->
                    throw IllegalArgumentException(errorMessage)
                }
            )

            val existing: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .get()
                .await()

            if (!existing.isEmpty) {
                throw IllegalStateException("帳號已存在")
            }

            val deletedAccount: String = "del_$account"
            val deletedExisting: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", deletedAccount)
                .get()
                .await()

            if (!deletedExisting.isEmpty) {
                throw IllegalStateException("帳號已被刪除，無法重新註冊")
            }

            val passwordToStore: String = when (passwordType) {
                PasswordType.PLAIN -> {

                    password
                }
                PasswordType.ENCRYPTED -> {

                    PasswordUtils.hashPassword(password)
                }
            }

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

    suspend fun loginUser(account: String, password: String): User? {
        return try {

            if (!validateAccountAndPassword(
                    account = account,
                    password = password,
                    operation = "登入",
                    onValidationFailed = { _: String -> }
                )
            ) {
                return null
            }

            var querySnapshot: QuerySnapshot = db.collection(collectionName)
                .whereEqualTo("account", account)
                .limit(1)
                .get()
                .await()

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

                    return null
                }
            }

            val document: QueryDocumentSnapshot = querySnapshot.documents.first() as QueryDocumentSnapshot

            val userData: Map<String, Any>? = document.data

            if (userData == null) {
                null
            } else {
                val storedPassword: String? = userData["password"] as? String

                if (storedPassword == null) {
                    null
                } else {

                    val passwordTypeStr = userData["passwordType"] as? String ?: "PLAIN"
                    val passwordType = try {
                        PasswordType.valueOf(passwordTypeStr)
                    } catch (e: IllegalArgumentException) {
                        PasswordType.PLAIN
                    }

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

                val passwordTypeStr = userData?.get("passwordType") as? String ?: "PLAIN"
                val passwordType = try {
                    PasswordType.valueOf(passwordTypeStr)
                } catch (e: IllegalArgumentException) {
                    PasswordType.PLAIN
                }

                val newPassword: String = when (passwordType) {
                    PasswordType.PLAIN -> {

                        "1111"
                    }
                    PasswordType.ENCRYPTED -> {

                        PasswordUtils.hashPassword("1111")
                    }
                }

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

    suspend fun softDeleteUser(account: String): Boolean {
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
                val userData: Map<String, Any>? = document.data

                if (userData == null) {
                    false
                } else {
                    val originalAccount: String = userData["account"] as? String ?: ""

                    if (originalAccount.startsWith("del_")) {
                        false
                    } else {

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

    suspend fun restoreUser(deletedAccount: String): Boolean {
        return try {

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

                    val restoredAccount: String = accountToQuery.substring(4)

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

    suspend fun createOrUpdateUser(user: User): Boolean {
        return try {
            if (user.id.isNullOrBlank()) {

                val docRef: DocumentReference = db.collection(collectionName)
                    .add(user.toMap())
                    .await()
                true
            } else {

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
