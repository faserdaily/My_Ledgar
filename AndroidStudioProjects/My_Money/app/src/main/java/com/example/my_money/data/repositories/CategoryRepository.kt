package com.example.my_money.data.repositories

import com.example.my_money.data.models.Category
import com.example.my_money.data.models.TransactionType

// ============================================================================
// 類別專用的 Repository (CategoryRepository)
// ============================================================================
// 這是類別資料的專用 Repository，封裝了類別相關的所有資料操作
//
// 設計原理：
// 1. 封裝 FirestoreRepository，提供類別專用的方法
// 2. 處理資料轉換：Category 物件 ↔ Map
// 3. 提供查詢方法：根據類型篩選（收入或支出類別）
//
// 資料關聯：
// Transaction.categoryId → Category.id（一對多）
// 一個類別可以對應多筆交易
//
// 使用場景：
// - 管理類別（新增、編輯、刪除）
// - 取得可用類別列表（用於下拉選單）
// - 篩選特定類型的類別（只顯示收入或支出類別）
// ============================================================================
// 主要方法：
//  - `addCategory()` - 新增類別
//  - `getAllCategories()` - 取得所有類別
//  - `getCategoriesByType()` - 根據類型取得類別（收入或支出）
//  - `getCategory()` - 根據 ID 取得單一類別
//  - `updateCategory()` - 更新類別
//  - `deleteCategory()` - 刪除類別
// ============================================================================
class CategoryRepository {
    // Firestore 底層操作類別
    private val firestoreRepo: FirestoreRepository = FirestoreRepository()  // FirestoreRepository：底層資料庫操作類別
    
    // Firestore 集合名稱
    // 所有類別資料都儲存在 "categories" 集合中
    private val collectionName: String = "categories"  // String：集合名稱

    // ========================================================================
    // 新增一個類別
    // ========================================================================
    // 功能：在 Firestore 中建立新的類別
    //
    // 原理：
    // 1. 將 Category 物件轉換為 Map
    // 2. 呼叫 FirestoreRepository.addDocument() 儲存
    // 3. Firestore 自動產生文件 ID
    //
    // 參數：
    //   - category: Category 物件，包含類別資訊
    //
    // 返回：
    //   - String?: 成功時返回文件 ID，失敗時返回 null
    //
    // 注意：
    //   - category.id 應該為 null（新增時）
    //   - 建議檢查類別名稱是否重複
    // ========================================================================
    suspend fun addCategory(category: Category): String? {
        // 將 Category 物件轉換為 Map
        val data: Map<String, Any> = category.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
        // 新增文件並返回 ID
        val result: String? = firestoreRepo.addDocument(collectionName, data)  // String?：文件 ID，失敗時為 null
        return result
    }

    // ========================================================================
    // 取得所有類別
    // ========================================================================
    // 功能：取得 Firestore 中所有類別
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.getDocuments() 取得所有文件
    // 2. 將每個文件的 Map 資料轉換為 Category 物件
    // 3. 返回 Category 列表
    //
    // 返回：
    //   - List<Category>: 所有類別
    //
    // 使用場景：
    //   - 顯示類別列表
    //   - 用於下拉選單
    // ========================================================================
    suspend fun getAllCategories(): List<Category> {
        // 取得所有文件的資料
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepo.getDocuments(collectionName)  // List<Pair<String, Map<String, Any>>>：文件列表，每個元素是 (ID, 資料) 配對
        // 將每個文件轉換為 Category 物件
        val result: List<Category> = documents.map { (id: String, data: Map<String, Any>) ->  // String：文件 ID，Map<String, Any>：文件資料
            Category.fromMap(id, data)
        }
        return result
    }

    // ========================================================================
    // 根據類型取得類別（只取得收入或支出類別）
    // ========================================================================
    // 功能：篩選出指定類型的類別（收入或支出）
    //
    // 原理：
    // 1. 先取得所有類別
    // 2. 使用 filter() 篩選出 type 符合的類別
    //
    // 參數：
    //   - type: TransactionType（INCOME 或 EXPENSE）
    //
    // 返回：
    //   - List<Category>: 符合條件的類別列表
    //
    // 使用場景：
    //   - 新增交易時，只顯示對應類型的類別
    //   - 例如：新增支出時，只顯示支出類別
    //
    // 注意：
    //   - 這是客戶端篩選，如果類別數量很大可能影響效能
    //   - 建議在 Firestore 使用查詢（where()）進行伺服器端篩選
    // ========================================================================
    suspend fun getCategoriesByType(type: TransactionType): List<Category> {
        // 取得所有類別
        val allCategories: List<Category> = getAllCategories()  // List<Category>：所有類別列表
        // 篩選出 type 符合的類別
        val result: List<Category> = allCategories.filter { it.type == type }  // List<Category>：符合條件的類別列表
        return result
    }

    // ========================================================================
    // 根據 ID 取得單一類別
    // ========================================================================
    // 功能：根據文件 ID 取得單一類別
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.getDocument() 取得文件資料
    // 2. 如果資料存在，轉換為 Category 物件
    // 3. 如果資料不存在，返回 null
    //
    // 參數：
    //   - id: 類別的文件 ID
    //
    // 返回：
    //   - Category?: 類別物件，不存在時返回 null
    //
    // 使用場景：
    //   - 編輯類別時，需要先讀取原始資料
    //   - 驗證類別是否存在
    // ========================================================================
    suspend fun getCategory(id: String): Category? {
        // 取得文件資料
        val data: Map<String, Any>? = firestoreRepo.getDocument(collectionName, id)  // Map<String, Any>?：文件資料，不存在時為 null
        // 如果資料存在，轉換為 Category 物件
        if (data != null) {
            val result: Category = Category.fromMap(id, data)  // Category：重建的類別物件
            return result
        } else {
            return null
        }
    }

    // ========================================================================
    // 更新類別
    // ========================================================================
    // 功能：更新現有類別
    //
    // 原理：
    // 1. 檢查 category.id 是否存在（必須有 ID 才能更新）
    // 2. 將 Category 物件轉換為 Map
    // 3. 呼叫 FirestoreRepository.updateDocument() 更新
    //
    // 參數：
    //   - category: Category 物件，必須包含 id
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - category.id 不能為 null
    //   - 更新類別名稱時，不會自動更新相關交易的 categoryId
    // ========================================================================
    suspend fun updateCategory(category: Category): Boolean {
        // 檢查是否有 ID
        return if (category.id != null) {
            // 轉換為 Map 並更新
            val data: Map<String, Any> = category.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
            firestoreRepo.updateDocument(collectionName, category.id, data)
        } else {
            // 沒有 ID，無法更新
            false
        }
    }

    // ========================================================================
    // 刪除類別
    // ========================================================================
    // 功能：刪除指定的類別
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.deleteDocument() 刪除文件
    // 2. 刪除是永久性的，無法恢復
    //
    // 參數：
    //   - id: 類別的文件 ID
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - 刪除前應該檢查是否有交易使用這個類別
    //   - 如果有交易使用，建議先提示使用者或禁止刪除
    //   - 可以考慮實作軟刪除（標記為已刪除，不實際刪除）
    // ========================================================================
    suspend fun deleteCategory(id: String): Boolean {
        // 呼叫底層方法刪除文件
        val result: Boolean = firestoreRepo.deleteDocument(collectionName, id)  // Boolean：操作是否成功
        return result
    }
}
