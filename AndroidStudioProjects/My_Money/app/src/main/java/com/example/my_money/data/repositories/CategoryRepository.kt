package com.example.my_money.data.repositories

import com.example.my_money.data.models.Category
import com.example.my_money.data.models.TransactionType

// ============================================================================
// 類別專用的 Repository (CategoryRepository)
// ============================================================================
// 備用方法：如果需要自定義類別或從資料庫查詢
// 注意：預設類別已硬編碼在 DefaultCategories 中，無需初始化
// ============================================================================
//** getCategory()    - 根據 ID 取得單一類別（備用）
//** updateCategory() - 更新類別（備用）
//** deleteCategory() - 刪除類別（備用）
// ============================================================================
class CategoryRepository {
    private val firestoreRepoCategory: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "categories"

    /**
     * 根據 ID 取得單一類別
     * 
     * 功能說明：
     * - 從 Firestore 中根據類別 ID 讀取單一類別資料
     * - 這是備用方法，預設類別已硬編碼在 DefaultCategories 中
     * - 如果類別不存在，返回 null
     * 
     * @param id 類別的唯一 ID（Firestore 文件 ID）
     * @return 找到類別就回傳類別資料，找不到就回傳 null
     */
    suspend fun getCategory(id: String): Category? {
        val data: Map<String, Any>? = firestoreRepoCategory.getDocument(collectionName, id)
        if (data != null) {
            return Category.fromMap(id, data)
        } else {
            return null
        }
    }

    /**
     * 更新類別
     * 
     * 功能說明：
     * - 更新 Firestore 中的類別資料
     * - 這是備用方法，預設類別已硬編碼在 DefaultCategories 中
     * - category.id 不能為 null，否則更新失敗
     * 
     * @param category 要更新的類別物件（必須包含有效的 id）
     * @return true 表示更新成功，false 表示更新失敗（通常是因為 id 為 null）
     */
    suspend fun updateCategory(category: Category): Boolean {
        return if (category.id != null) {
            val data: Map<String, Any> = category.toMap()
            firestoreRepoCategory.updateDocument(collectionName, category.id, data)
        } else {
            false
        }
    }

    /**
     * 刪除類別
     * 
     * 功能說明：
     * - 從 Firestore 中刪除指定的類別
     * - 這是備用方法，預設類別已硬編碼在 DefaultCategories 中
     * - 刪除後無法恢復
     * 
     * @param id 要刪除的類別 ID
     * @return true 表示刪除成功，false 表示刪除失敗
     */
    suspend fun deleteCategory(id: String): Boolean {
        return firestoreRepoCategory.deleteDocument(collectionName, id)
    }
}
