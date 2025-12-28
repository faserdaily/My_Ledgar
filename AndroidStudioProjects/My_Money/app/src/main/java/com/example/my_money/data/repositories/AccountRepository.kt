package com.example.my_money.data.repositories

import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType

class AccountRepository {
    private val firestoreRepoAccount: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "accounts"

    suspend fun isAccountNameExists(userId: String, accountName: String, excludeAccountId: String? = null): Boolean {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.any { account ->
            account.userId == userId &&
            account.name == accountName &&
            account.id != excludeAccountId
        }
    }

    suspend fun addAccount(account: Account): String? {
        if (isAccountNameExists(account.userId, account.name)) {
            throw IllegalStateException("帳戶名稱已存在，請使用其他名稱")
        }

        val data: Map<String, Any> = account.toMap()
        return firestoreRepoAccount.addDocument(collectionName, data)
    }

    suspend fun getAllAccounts(): List<Account> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoAccount.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Account.fromMap(id, data)
        }
    }

    suspend fun getAccountsByUserId(userId: String): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.filter { it.userId == userId }
    }

    suspend fun getAccountsByType(type: AccountType): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.filter { it.type == type }
    }

    suspend fun getAccount(id: String): Account? {
        val data: Map<String, Any>? = firestoreRepoAccount.getDocument(collectionName, id)
        if (data != null) {
            return Account.fromMap(id, data)
        } else {
            return null
        }
    }

    suspend fun updateAccount(account: Account): Boolean {
        return if (account.id != null) {

            if (isAccountNameExists(account.userId, account.name, excludeAccountId = account.id)) {
                throw IllegalStateException("帳戶名稱已存在，請使用其他名稱")
            }

            val data: Map<String, Any> = account.toMap()
            firestoreRepoAccount.updateDocument(collectionName, account.id, data)
        } else {
            false
        }
    }

    suspend fun updateAccountBalance(accountId: String, newBalance: Double): Boolean {
        val account: Account? = getAccount(accountId)
        return if (account != null) {
            val updatedAccount: Account = account.copy(balance = newBalance)
            updateAccount(updatedAccount)
        } else {
            false
        }
    }

    suspend fun deleteAccount(id: String): Boolean {
        return firestoreRepoAccount.deleteDocument(collectionName, id)
    }
}
