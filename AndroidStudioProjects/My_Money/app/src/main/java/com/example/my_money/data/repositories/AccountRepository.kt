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

    /**
     * 檢查帳戶名稱在此(使用者)是否已經重復了
     * 
     * 功能說明：
     * - 同一個使用者不能有兩個「名稱相同」的帳戶
     * - 簡單說：檢查的是「帳戶名稱」是否重複，不是「帳戶類型」是否重複
     *
     * @return true 表示這個名稱已經被用過了，false 表示可以使用這個名稱
     */
    suspend fun isAccountNameExists(userId: String, accountName: String, excludeAccountId: String? = null): Boolean {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.any { account ->
            account.userId == userId && 
            account.name == accountName && 
            account.id != excludeAccountId  // 編輯時排除自己
        }
    }

    /**
     * 新增一個帳戶
     * 
     * 功能說明：
     * - 會先檢查這個使用者的帳戶名稱是否已經存在
     * - 如果名稱重複，會拋出錯誤訊息「帳戶名稱已存在，請使用其他名稱」
     * - 如果名稱沒問題，就會把帳戶存到資料庫
     * @return 成功的話回傳新帳戶的 ID，失敗回傳 null
     */
    suspend fun addAccount(account: Account): String? {
        if (isAccountNameExists(account.userId, account.name)) {
            throw IllegalStateException("帳戶名稱已存在，請使用其他名稱")
        }
        
        val data: Map<String, Any> = account.toMap()
        return firestoreRepoAccount.addDocument(collectionName, data)
    }

    /**
     * 取得資料庫中所有的帳戶
     * 
     * 功能說明：
     * - 會把所有人的帳戶都取回來（不只是當前使用者的）
     * - 所以通常會搭配 getAccountsByUserId() 來篩選出特定使用者的帳戶
     * - 這個方法主要是給其他方法內部使用
     * 
     * @return 所有帳戶的列表
     */
    suspend fun getAllAccounts(): List<Account> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoAccount.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Account.fromMap(id, data)
        }
    }

    /**
     * 取得某個使用者的所有帳戶
     * 
     * 功能說明：
     * - 根據使用者 ID 來篩選帳戶
     * - 例如：傳入使用者 A 的 ID，就會回傳使用者 A 的所有帳戶（現金、銀行、信用卡等）
     * - 這個方法會先取得所有帳戶，然後在手機端篩選（不是直接在資料庫查詢）
     *
     * @return 該使用者的所有帳戶列表
     */
    suspend fun getAccountsByUserId(userId: String): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.filter { it.userId == userId }
    }

    /**
     * 根據帳戶類型取得帳戶
     * 
     * 功能說明：
     * - 可以篩選出特定類型的帳戶
     * - 例如：只取得「現金」類型的帳戶，或只取得「銀行」類型的帳戶
     * - 這個方法會先取得所有帳戶，然後在手機端篩選（不是直接在資料庫查詢）
     * 
     * @param type 帳戶類型（現金、銀行、信用卡等）
     * @return 符合該類型的所有帳戶列表
     */
    suspend fun getAccountsByType(type: AccountType): List<Account> {
        val allAccounts: List<Account> = getAllAccounts()
        return allAccounts.filter { it.type == type }
    }

    /**
     * 用帳戶 ID 找出一個帳戶相關資訊
     * 功能說明：
     * - 給你一個「帳戶 ID」（不是使用者 ID），幫你找出這個帳戶的所有資料
     * @return 找到帳戶就回傳帳戶資料，找不到就回傳 null
     */
    suspend fun getAccount(id: String): Account? {
        val data: Map<String, Any>? = firestoreRepoAccount.getDocument(collectionName, id)
        if (data != null) {
            return Account.fromMap(id, data)
        } else {
            return null
        }
    }

    /**
     * 更新帳戶資料
     * 
     * 功能說明：
     * - 用來修改帳戶的名稱、類型、餘額等資料
     * - 會先檢查帳戶名稱是否和其他帳戶重複（但會排除自己，避免無法儲存）
     * - 帳戶必須要有 ID 才能更新（新帳戶要用 addAccount()）
     * 
     * @param account 要更新的帳戶資料（必須包含 id）
     * @return true 表示更新成功，false 表示失敗（通常是因為沒有 id）
     */
    suspend fun updateAccount(account: Account): Boolean {
        return if (account.id != null) {
            // 編輯時也要檢查帳戶名稱是否和其他帳戶重複（但排除自己）
            if (isAccountNameExists(account.userId, account.name, excludeAccountId = account.id)) {
                throw IllegalStateException("帳戶名稱已存在，請使用其他名稱")
            }
            
            val data: Map<String, Any> = account.toMap()
            firestoreRepoAccount.updateDocument(collectionName, account.id, data)
        } else {
            false
        }
    }

    /**
     * 只更新帳戶的餘額
     * 功能說明：
     * - 只修改帳戶的餘額，其他資料（名稱、類型等）都不會動
     * @param accountId 要更新的帳戶 ID
     * @param newBalance 新的餘額數字
     * @return true 表示更新成功，false 表示找不到該帳戶
     */
    suspend fun updateAccountBalance(accountId: String, newBalance: Double): Boolean {
        val account: Account? = getAccount(accountId)
        return if (account != null) {
            val updatedAccount: Account = account.copy(balance = newBalance)
            updateAccount(updatedAccount)
        } else {
            false
        }
    }

    /**
     * 刪除帳戶
     * 
     * 功能說明：
     * - 根據帳戶 ID 刪除帳戶
     * @param id 要刪除的帳戶 ID
     * @return true 表示刪除成功，false 表示刪除失敗
     */
    suspend fun deleteAccount(id: String): Boolean {
        return firestoreRepoAccount.deleteDocument(collectionName, id)
    }
}
