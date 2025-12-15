package com.example.my_money.data.repositories

import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionType
import com.example.my_money.utils.DateUtils

// ============================================================================
// 交易專用的 Repository (TransactionRepository)
// ============================================================================
// 封裝交易相關的所有資料操作
// 資料關聯：User.id → Transaction.userId（一對多）、Category.id → Transaction.categoryId（一對多）、Account.id → Transaction.accountId（一對多）
// ============================================================================
//** addTransaction()              - 新增交易記錄
//** getAllTransactions()          - 取得所有交易記錄
//** getTransactionsByUserId()     - 根據使用者 ID 取得交易（客戶端篩選，按日期倒序）
//** getTransactionsByCategory()   - 根據類別 ID 取得交易（客戶端篩選）
//** getTransactionsByAccount()    - 根據帳戶 ID 取得交易（客戶端篩選）
//** getTransactionsByType()        - 根據類型取得交易（收入或支出，客戶端篩選）
//** getTransaction()              - 根據 ID 取得單一交易
//** updateTransaction()           - 更新交易（自動更新 updatedAt，transaction.id 不能為 null）
//** deleteTransaction()           - 刪除交易
// ============================================================================
class TransactionRepository {
    private val firestoreRepoTransaction: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "transactions"

    /**
     * 新增交易記錄
     * 
     * 功能說明：
     * - 將新的交易記錄添加到 Firestore
     * - Firestore 會自動生成唯一的交易 ID
     * - 異常時返回 null
     * 
     * @param transaction 要新增的交易物件
     * @return 成功返回新交易的 ID，失敗返回 null
     */
    suspend fun addTransaction(transaction: Transaction): String? {
        val data: Map<String, Any> = transaction.toMap()
        return firestoreRepoTransaction.addDocument(collectionName, data)
    }

    /**
     * 取得所有交易記錄
     * 
     * 功能說明：
     * - 從 Firestore 讀取所有交易記錄（不分使用者）
     * - 返回所有交易的完整列表
     * - 注意：大集合可能很慢，建議在後台線程執行
     * 
     * @return 所有交易記錄的列表
     */
    suspend fun getAllTransactions(): List<Transaction> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoTransaction.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Transaction.fromMap(id, data)
        }
    }

    /**
     * 根據使用者 ID 取得交易（客戶端篩選，按日期倒序排列）
     * 
     * 功能說明：
     * - 從所有交易中篩選出指定使用者的交易
     * - 按交易日期倒序排列（最新的在上面）
     * - 這是客戶端篩選，會先取得所有交易再過濾
     * 
     * @param userId 使用者的 ID
     * @return 該使用者的交易列表（按日期倒序）
     */
    suspend fun getTransactionsByUserId(userId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        val userTransactions: List<Transaction> = allTransactions.filter { it.userId == userId }
        
        // 按交易日期倒序排列（最新的在上面）
        val sortedTransactions: List<Transaction> = userTransactions.sortedByDescending { transaction: Transaction ->
            DateUtils.convertDateToLong(transaction.date)
        }
        
        return sortedTransactions
    }

    /**
     * 根據類別 ID 取得交易（客戶端篩選）
     * 
     * 功能說明：
     * - 從所有交易中篩選出指定類別的交易
     * - 例如：找出所有「餐飲」類別的交易
     * - 這是客戶端篩選，會先取得所有交易再過濾
     * 
     * @param categoryId 類別的 ID
     * @return 該類別的交易列表
     */
    suspend fun getTransactionsByCategory(categoryId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.categoryId == categoryId }
    }

    /**
     * 根據帳戶 ID 取得交易（客戶端篩選）
     * 
     * 功能說明：
     * - 從所有交易中篩選出指定帳戶的交易
     * - 例如：找出所有「現金」帳戶的交易
     * - 這是客戶端篩選，會先取得所有交易再過濾
     * 
     * @param accountId 帳戶的 ID
     * @return 該帳戶的交易列表
     */
    suspend fun getTransactionsByAccount(accountId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.accountId == accountId }
    }

    /**
     * 根據類型取得交易（收入或支出，客戶端篩選）
     * 
     * 功能說明：
     * - 從所有交易中篩選出指定類型的交易
     * - 例如：找出所有「收入」或「支出」的交易
     * - 這是客戶端篩選，會先取得所有交易再過濾
     * 
     * @param type 交易類型（收入或支出）
     * @return 該類型的交易列表
     */
    suspend fun getTransactionsByType(type: TransactionType): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.type == type }
    }

    /**
     * 根據 ID 取得單一交易
     * 
     * 功能說明：
     * - 根據交易 ID 從 Firestore 讀取單一交易資料
     * - 如果交易不存在，返回 null
     * 
     * @param id 交易的唯一 ID（Firestore 文件 ID）
     * @return 找到交易就回傳交易資料，找不到就回傳 null
     */
    suspend fun getTransaction(id: String): Transaction? {
        val data: Map<String, Any>? = firestoreRepoTransaction.getDocument(collectionName, id)
        if (data != null) {
            return Transaction.fromMap(id, data)
        } else {
            return null
        }
    }

    /**
     * 更新交易（自動更新 updatedAt 時間戳記）
     * 
     * 功能說明：
     * - 更新 Firestore 中的交易資料
     * - 會自動更新 updatedAt 時間戳記為當前伺服器時間
     * - transaction.id 不能為 null，否則更新失敗
     * 
     * @param transaction 要更新的交易物件（必須包含有效的 id）
     * @return true 表示更新成功，false 表示更新失敗（通常是因為 id 為 null）
     */
    suspend fun updateTransaction(transaction: Transaction): Boolean {
        return if (transaction.id != null) {
            val updatedTransaction: Transaction = transaction.copy(
                updatedAt = firestoreRepoTransaction.serverTimestamp()
            )
            val data: Map<String, Any> = updatedTransaction.toMap()
            firestoreRepoTransaction.updateDocument(collectionName, transaction.id, data)
        } else {
            false
        }
    }

    /**
     * 刪除交易
     * 
     * 功能說明：
     * - 從 Firestore 中刪除指定的交易
     * - 刪除後無法恢復
     * - 注意：刪除交易不會自動更新帳戶餘額，需要手動處理
     * 
     * @param id 要刪除的交易 ID
     * @return true 表示刪除成功，false 表示刪除失敗
     */
    suspend fun deleteTransaction(id: String): Boolean {
        return firestoreRepoTransaction.deleteDocument(collectionName, id)
    }
}
