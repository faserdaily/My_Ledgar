package com.example.my_money.data.repositories

import com.example.my_money.data.models.Category
import com.example.my_money.data.models.TransactionType

class CategoryRepository {
    private val firestoreRepoCategory: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "categories"

    suspend fun getCategory(id: String): Category? {
        val data: Map<String, Any>? = firestoreRepoCategory.getDocument(collectionName, id)
        if (data != null) {
            return Category.fromMap(id, data)
        } else {
            return null
        }
    }

    suspend fun updateCategory(category: Category): Boolean {
        return if (category.id != null) {
            val data: Map<String, Any> = category.toMap()
            firestoreRepoCategory.updateDocument(collectionName, category.id, data)
        } else {
            false
        }
    }

    suspend fun deleteCategory(id: String): Boolean {
        return firestoreRepoCategory.deleteDocument(collectionName, id)
    }
}
