package com.example.my_money.data.repositories

import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionType
import com.google.firebase.Timestamp

// ============================================================================
// 交易專用的 Repository (TransactionRepository)
// ============================================================================
// 封裝交易相關的所有資料操作
// ============================================================================
//** addTransaction()              - 新增交易記錄
//** getAllTransactions()          - 取得所有交易記錄
//** getTransactionsByCategory()   - 根據類別 ID 取得交易（客戶端篩選）
//** getTransactionsByAccount()   - 根據帳戶 ID 取得交易（客戶端篩選）
//** getTransactionsByType()       - 根據類型取得交易（收入或支出，客戶端篩選）
//** getTransaction()              - 根據 ID 取得單一交易
//** updateTransaction()           - 更新交易（自動更新 updatedAt，transaction.id 不能為 null）
//** deleteTransaction()           - 刪除交易
// ============================================================================
class TransactionRepository {
    private val firestoreRepoTransaction: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "transactions"

    // 新增交易記錄
    suspend fun addTransaction(transaction: Transaction): String? {
        val data: Map<String, Any> = transaction.toMap()
        return firestoreRepoTransaction.addDocument(collectionName, data)
    }

    // 取得所有交易記錄
    suspend fun getAllTransactions(): List<Transaction> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoTransaction.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Transaction.fromMap(id, data)
        }
    }

    // 根據使用者 ID 取得交易（客戶端篩選，按日期倒序排列）
    suspend fun getTransactionsByUserId(userId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        val userTransactions: List<Transaction> = allTransactions.filter { it.userId == userId }
        
        // 按交易日期倒序排列（最新的在上面）
        val sortedTransactions: List<Transaction> = userTransactions.sortedByDescending { transaction: Transaction ->
            // 將交易日期轉換為 Long 時間戳進行比較
            val transactionDate: Long = when (val dateValue = transaction.date) {
                is Long -> dateValue
                is Timestamp -> dateValue.toDate().time
                else -> 0L
            }
            transactionDate
        }
        
        return sortedTransactions
    }

    // 根據類別 ID 取得交易（客戶端篩選）
    suspend fun getTransactionsByCategory(categoryId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.categoryId == categoryId }
    }

    // 根據帳戶 ID 取得交易（客戶端篩選）
    suspend fun getTransactionsByAccount(accountId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.accountId == accountId }
    }

    // 根據類型取得交易（收入或支出，客戶端篩選）
    suspend fun getTransactionsByType(type: TransactionType): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.type == type }
    }

    // 根據 ID 取得單一交易
    suspend fun getTransaction(id: String): Transaction? {
        val data: Map<String, Any>? = firestoreRepoTransaction.getDocument(collectionName, id)
        return data?.let { Transaction.fromMap(id, it) }
    }

    // 更新交易（自動更新 updatedAt 時間戳記，transaction.id 不能為 null）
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

    // 刪除交易
    suspend fun deleteTransaction(id: String): Boolean {
        return firestoreRepoTransaction.deleteDocument(collectionName, id)
    }
}
