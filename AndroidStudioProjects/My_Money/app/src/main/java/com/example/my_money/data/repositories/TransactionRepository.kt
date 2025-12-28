package com.example.my_money.data.repositories

import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionType
import com.example.my_money.utils.DateUtils

class TransactionRepository {
    private val firestoreRepoTransaction: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "transactions"

    suspend fun addTransaction(transaction: Transaction): String? {
        val data: Map<String, Any> = transaction.toMap()
        return firestoreRepoTransaction.addDocument(collectionName, data)
    }

    suspend fun getAllTransactions(): List<Transaction> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoTransaction.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Transaction.fromMap(id, data)
        }
    }

    suspend fun getTransactionsByUserId(userId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        val userTransactions: List<Transaction> = allTransactions.filter { it.userId == userId }

        val sortedTransactions: List<Transaction> = userTransactions.sortedByDescending { transaction: Transaction ->
            DateUtils.convertDateToLong(transaction.date)
        }

        return sortedTransactions
    }

    suspend fun getTransactionsByCategory(categoryId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.categoryId == categoryId }
    }

    suspend fun getTransactionsByAccount(accountId: String): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.accountId == accountId }
    }

    suspend fun getTransactionsByType(type: TransactionType): List<Transaction> {
        val allTransactions: List<Transaction> = getAllTransactions()
        return allTransactions.filter { it.type == type }
    }

    suspend fun getTransaction(id: String): Transaction? {
        val data: Map<String, Any>? = firestoreRepoTransaction.getDocument(collectionName, id)
        if (data != null) {
            return Transaction.fromMap(id, data)
        } else {
            return null
        }
    }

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

    suspend fun deleteTransaction(id: String): Boolean {
        return firestoreRepoTransaction.deleteDocument(collectionName, id)
    }
}
