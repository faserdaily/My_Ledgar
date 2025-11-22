package com.example.my_money.data.repositories

import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType

// ============================================================================
// 帳戶專用的 Repository (AccountRepository)
// ============================================================================
// 封裝帳戶相關的所有資料操作
// 資料關聯：User.id → Account.userId（一對多）
// ============================================================================
//** addAccount()           - 新增帳戶
//** getAllAccounts()       - 取得所有帳戶
//** getAccountsByUserId()  - 根據使用者 ID 取得帳戶（客戶端篩選）
//** getAccountsByType()    - 根據類型取得帳戶（客戶端篩選）
//** getAccount()           - 根據 ID 取得單一帳戶
//** updateAccount()        - 更新帳戶（account.id 不能為 null）
//** updateAccountBalance() - 只更新帳戶餘額
//** deleteAccount()        - 刪除帳戶
// ============================================================================
class AccountRepository {
    private val firestoreRepo: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "accounts"

    // 新增帳戶
    suspend fun addAccount(account: Account): String? {
        val data: Map<String, Any> = account.toMap()
        return firestoreRepo.addDocument(collectionName, data)
    }

    // 取得所有帳戶
    suspend fun getAllAccounts(): List<Account> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepo.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Account.fromMap(id, data)
        }
    }

    // 根據使用者 ID 取得帳戶（客戶端篩選）
    suspend fun getAccountsByUserId(userId: String): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        // 根據 userId 篩選，並按帳戶名稱去重（保留第一個出現的帳戶）
        return allAccounts.filter { it.userId == userId }
            .distinctBy { it.name }
    }

    // 根據使用者 ID 取得該 ID 所有帳戶（客戶端篩選）
    suspend fun getAllAccountsByUserId(userId: String): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        // 根據 userId 篩選，保留所有帳戶
        return allAccounts.filter { it.userId == userId }
    }

    // 根據類型取得帳戶（客戶端篩選）
    suspend fun getAccountsByType(type: AccountType): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.filter { it.type == type }
    }

    // 根據 ID 取得單一帳戶
    suspend fun getAccount(id: String): Account? {
        val data: Map<String, Any>? = firestoreRepo.getDocument(collectionName, id)
        return data?.let { Account.fromMap(id, it) }
    }

    // 更新帳戶（account.id 不能為 null）
    suspend fun updateAccount(account: Account): Boolean {
        return if (account.id != null) {
            val data: Map<String, Any> = account.toMap()
            firestoreRepo.updateDocument(collectionName, account.id, data)
        } else {
            false
        }
    }

    // 只更新帳戶餘額
    suspend fun updateAccountBalance(accountId: String, newBalance: Double): Boolean {
        val account: Account? = getAccount(accountId)
        return if (account != null) {
            val updatedAccount: Account = account.copy(balance = newBalance)
            updateAccount(updatedAccount)
        } else {
            false
        }
    }

    // 刪除帳戶
    suspend fun deleteAccount(id: String): Boolean {
        return firestoreRepo.deleteDocument(collectionName, id)
    }
}
