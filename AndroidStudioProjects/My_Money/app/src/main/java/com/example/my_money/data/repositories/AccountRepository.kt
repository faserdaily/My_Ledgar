package com.example.my_money.data.repositories

import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType

// ============================================================================
// 帳戶專用的 Repository (AccountRepository)
// ============================================================================
// 封裝帳戶相關的所有資料操作
// 資料關聯：User.id → Account.userId（一對多）
// 唯一性約束：同一 userId 下的 account.name 必須唯一
// ============================================================================
//** isAccountNameExists()  - 檢查帳戶名稱是否在同一 userId 下已存在（唯一性驗證）
//** addAccount()           - 新增帳戶（檢查唯一性）
//** getAllAccounts()       - 取得所有帳戶
//** getAccountsByUserId()  - 根據使用者 ID 取得帳戶（客戶端篩選）
//** getAccountsByType()    - 根據類型取得帳戶（客戶端篩選）
//** getAccount()           - 根據 ID 取得單一帳戶
//** updateAccount()        - 更新帳戶（account.id 不能為 null，檢查唯一性）
//** updateAccountBalance() - 只更新帳戶餘額
//** deleteAccount()        - 刪除帳戶
// ============================================================================
class AccountRepository {
    private val firestoreRepoAccount: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "accounts"

    // 檢查帳戶名稱是否在同一 userId 下已存在（唯一性驗證）
    suspend fun isAccountNameExists(userId: String, accountName: String, excludeAccountId: String? = null): Boolean {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.any { account ->
            account.userId == userId && 
            account.name == accountName && 
            account.id != excludeAccountId  // 編輯時排除自己
        }
    }

    // 新增帳戶（檢查唯一性）
    suspend fun addAccount(account: Account): String? {
        // 檢查帳戶名稱是否已存在
        if (isAccountNameExists(account.userId, account.name)) {
            throw IllegalStateException("帳戶名稱已存在，請使用其他名稱")
        }
        
        val data: Map<String, Any> = account.toMap()
        return firestoreRepoAccount.addDocument(collectionName, data)
    }

    // 取得所有帳戶
    suspend fun getAllAccounts(): List<Account> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoAccount.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Account.fromMap(id, data)
        }
    }

    // 根據使用者 ID 取得該 ID 所有帳戶（客戶端篩選）
    // 一個 userId 不應該有同名帳戶，所以直接篩選即可
    suspend fun getAccountsByUserId(userId: String): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.filter { it.userId == userId }
    }

    // 根據類型取得帳戶（客戶端篩選）
    suspend fun getAccountsByType(type: AccountType): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.filter { it.type == type }
    }

    // 根據 ID 取得單一帳戶，不常用
    suspend fun getAccount(id: String): Account? {
        val data: Map<String, Any>? = firestoreRepoAccount.getDocument(collectionName, id)
        if (data != null) {
            return Account.fromMap(id, data)
        } else {
            return null
        }
    }

    // 更新帳戶（account.id 不能為 null，檢查唯一性）
    suspend fun updateAccount(account: Account): Boolean {
        return if (account.id != null) {
            // 編輯時也要檢查帳戶名稱唯一性（排除自己）
            if (isAccountNameExists(account.userId, account.name, excludeAccountId = account.id)) {
                throw IllegalStateException("帳戶名稱已存在，請使用其他名稱")
            }
            
            val data: Map<String, Any> = account.toMap()
            firestoreRepoAccount.updateDocument(collectionName, account.id, data)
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
        return firestoreRepoAccount.deleteDocument(collectionName, id)
    }
}
