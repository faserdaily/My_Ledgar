package com.example.my_money.data.repositories

import com.example.my_money.data.models.Category
import com.example.my_money.data.models.TransactionType

// ============================================================================
// 類別專用的 Repository (CategoryRepository)
// ============================================================================
// 封裝類別相關的所有資料操作
// 資料關聯：Transaction.categoryId → Category.id（一對多）
// ============================================================================
//** addCategory()          - 新增類別
//** getAllCategories()     - 取得所有類別
//** getCategoriesByType()  - 根據類型取得類別（收入或支出，客戶端篩選）
//** getCategory()          - 根據 ID 取得單一類別
//** updateCategory()       - 更新類別（category.id 不能為 null）
//** deleteCategory()       - 刪除類別
// ============================================================================
class CategoryRepository {
    private val firestoreRepoCategory: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "categories"

    // 新增類別
    suspend fun addCategory(category: Category): String? {
        val data: Map<String, Any> = category.toMap()
        return firestoreRepoCategory.addDocument(collectionName, data)
    }

    // 取得所有類別
    suspend fun getAllCategories(): List<Category> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoCategory.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Category.fromMap(id, data)
        }
    }

    // 根據類型取得類別（收入或支出，客戶端篩選）
    // 例：當你呼叫
    //     getCategoriesByType(TransactionType.Income) 時
    //     只有 it.type == Income 的物件才會被保留
    suspend fun getCategoriesByType(type: TransactionType): List<Category> {
        val allCategories: List<Category> = getAllCategories()
        return allCategories.filter { it.type == type }
    }

    // 根據 ID 取得單一類別
    suspend fun getCategory(id: String): Category? {
        val data: Map<String, Any>? = firestoreRepoCategory.getDocument(collectionName, id)
        return data?.let { Category.fromMap(id, it) }
    }

    // 更新類別（category.id 不能為 null）
    suspend fun updateCategory(category: Category): Boolean {
        return if (category.id != null) {
            val data: Map<String, Any> = category.toMap()
            firestoreRepoCategory.updateDocument(collectionName, category.id, data)
        } else {
            false
        }
    }

    // 刪除類別
    suspend fun deleteCategory(id: String): Boolean {
        return firestoreRepoCategory.deleteDocument(collectionName, id)
    }
}
