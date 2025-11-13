package com.example.my_money.data.repositories

import com.example.my_money.data.models.Budget
import com.example.my_money.data.models.BudgetPeriod

// ============================================================================
// 預算專用的 Repository (BudgetRepository)
// ============================================================================
// 這是預算資料的專用 Repository，封裝了預算相關的所有資料操作
//
// 設計原理：
// 1. 封裝 FirestoreRepository，提供預算專用的方法
// 2. 處理資料轉換：Budget 物件 ↔ Map
// 3. 提供查詢方法：根據類別、期間篩選
//
// 資料關聯：
// Budget.categoryId → Category.id（多對一）
// 一個類別可以有多個不同期間的預算
//
// 使用場景：
// - 管理預算（新增、編輯、刪除）
// - 查看預算列表
// - 根據類別或期間篩選預算
// - 追蹤預算使用情況
// ============================================================================
// 主要方法：
//  - `addBudget()` - 新增預算
//  - `getAllBudgets()` - 取得所有預算
//  - `getBudgetsByCategory()` - 根據類別 ID 取得預算
//  - `getBudgetsByPeriod()` - 根據期間類型取得預算（每日/每週/每月/每年）
//  - `getBudget()` - 根據 ID 取得單一預算
//  - `updateBudget()` - 更新預算
//  - `deleteBudget()` - 刪除預算
// ============================================================================
class BudgetRepository {
    // Firestore 底層操作類別
    private val firestoreRepo: FirestoreRepository = FirestoreRepository()  // FirestoreRepository：底層資料庫操作類別
    
    // Firestore 集合名稱
    // 所有預算資料都儲存在 "budgets" 集合中
    private val collectionName: String = "budgets"  // String：集合名稱

    // ========================================================================
    // 新增一個預算
    // ========================================================================
    // 功能：在 Firestore 中建立新的預算
    //
    // 原理：
    // 1. 將 Budget 物件轉換為 Map
    // 2. 呼叫 FirestoreRepository.addDocument() 儲存
    // 3. Firestore 自動產生文件 ID
    //
    // 參數：
    //   - budget: Budget 物件，包含預算資訊
    //
    // 返回：
    //   - String?: 成功時返回文件 ID，失敗時返回 null
    //
    // 注意：
    //   - budget.id 應該為 null（新增時）
    //   - startDate 會自動使用伺服器時間
    //   - 建議檢查是否已存在相同類別和期間的預算
    // ========================================================================
    suspend fun addBudget(budget: Budget): String? {
        // 將 Budget 物件轉換為 Map
        val data: Map<String, Any> = budget.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
        // 新增文件並返回 ID
        val result: String? = firestoreRepo.addDocument(collectionName, data)  // String?：文件 ID，失敗時為 null
        return result
    }

    // ========================================================================
    // 取得所有預算
    // ========================================================================
    // 功能：取得 Firestore 中所有預算
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.getDocuments() 取得所有文件
    // 2. 將每個文件的 Map 資料轉換為 Budget 物件
    // 3. 返回 Budget 列表
    //
    // 返回：
    //   - List<Budget>: 所有預算
    //
    // 使用場景：
    //   - 顯示預算列表
    //   - 計算總預算
    // ========================================================================
    suspend fun getAllBudgets(): List<Budget> {
        // 取得所有文件的資料
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepo.getDocuments(collectionName)  // List<Pair<String, Map<String, Any>>>：文件列表，每個元素是 (ID, 資料) 配對
        // 將每個文件轉換為 Budget 物件
        val result: List<Budget> = documents.map { (id: String, data: Map<String, Any>) ->  // String：文件 ID，Map<String, Any>：文件資料
            Budget.fromMap(id, data)
        }
        return result
    }

    // ========================================================================
    // 根據類別 ID 取得預算
    // ========================================================================
    // 功能：篩選出屬於指定類別的所有預算
    //
    // 原理：
    // 1. 先取得所有預算
    // 2. 使用 filter() 篩選出 categoryId 符合的預算
    //
    // 參數：
    //   - categoryId: 類別 ID（參照 Category 集合）
    //
    // 返回：
    //   - List<Budget>: 符合條件的預算列表
    //
    // 使用場景：
    //   - 查看特定類別的所有預算（可能有多個期間）
    //   - 計算類別的總預算
    //
    // 注意：
    //   - 這是客戶端篩選，如果預算數量很大可能影響效能
    //   - 建議在 Firestore 使用查詢（where()）進行伺服器端篩選
    // ========================================================================
    suspend fun getBudgetsByCategory(categoryId: String): List<Budget> {
        // 取得所有預算
        val allBudgets: List<Budget> = getAllBudgets()  // List<Budget>：所有預算列表
        // 篩選出 categoryId 符合的預算
        val result: List<Budget> = allBudgets.filter { it.categoryId == categoryId }  // List<Budget>：符合條件的預算列表
        return result
    }

    // ========================================================================
    // 根據期間類型取得預算
    // ========================================================================
    // 功能：篩選出指定期間類型的所有預算
    //
    // 原理：
    // 1. 先取得所有預算
    // 2. 使用 filter() 篩選出 period 符合的預算
    //
    // 參數：
    //   - period: BudgetPeriod（DAILY、WEEKLY、MONTHLY、YEARLY）
    //
    // 返回：
    //   - List<Budget>: 符合條件的預算列表
    //
    // 使用場景：
    //   - 只顯示每月預算
    //   - 只顯示每週預算
    //   - 分類顯示不同期間的預算
    // ========================================================================
    suspend fun getBudgetsByPeriod(period: BudgetPeriod): List<Budget> {
        // 取得所有預算
        val allBudgets: List<Budget> = getAllBudgets()  // List<Budget>：所有預算列表
        // 篩選出 period 符合的預算
        val result: List<Budget> = allBudgets.filter { it.period == period }  // List<Budget>：符合條件的預算列表
        return result
    }

    // ========================================================================
    // 根據 ID 取得單一預算
    // ========================================================================
    // 功能：根據文件 ID 取得單一預算
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.getDocument() 取得文件資料
    // 2. 如果資料存在，轉換為 Budget 物件
    // 3. 如果資料不存在，返回 null
    //
    // 參數：
    //   - id: 預算的文件 ID
    //
    // 返回：
    //   - Budget?: 預算物件，不存在時返回 null
    //
    // 使用場景：
    //   - 編輯預算時，需要先讀取原始資料
    //   - 查看預算詳情
    // ========================================================================
    suspend fun getBudget(id: String): Budget? {
        // 取得文件資料
        val data: Map<String, Any>? = firestoreRepo.getDocument(collectionName, id)  // Map<String, Any>?：文件資料，不存在時為 null
        // 如果資料存在，轉換為 Budget 物件
        if (data != null) {
            val result: Budget = Budget.fromMap(id, data)  // Budget：重建的預算物件
            return result
        } else {
            return null
        }
    }

    // ========================================================================
    // 更新預算
    // ========================================================================
    // 功能：更新現有預算
    //
    // 原理：
    // 1. 檢查 budget.id 是否存在（必須有 ID 才能更新）
    // 2. 將 Budget 物件轉換為 Map
    // 3. 呼叫 FirestoreRepository.updateDocument() 更新
    //
    // 參數：
    //   - budget: Budget 物件，必須包含 id
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - budget.id 不能為 null
    //   - 可以更新任何欄位，包括金額、期間等
    // ========================================================================
    suspend fun updateBudget(budget: Budget): Boolean {
        // 檢查是否有 ID
        return if (budget.id != null) {
            // 轉換為 Map 並更新
            val data: Map<String, Any> = budget.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
            firestoreRepo.updateDocument(collectionName, budget.id, data)
        } else {
            // 沒有 ID，無法更新
            false
        }
    }

    // ========================================================================
    // 刪除預算
    // ========================================================================
    // 功能：刪除指定的預算
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.deleteDocument() 刪除文件
    // 2. 刪除是永久性的，無法恢復
    //
    // 參數：
    //   - id: 預算的文件 ID
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - 刪除前應該確認使用者意圖
    //   - 可以考慮實作軟刪除（標記為已刪除，不實際刪除）
    // ========================================================================
    suspend fun deleteBudget(id: String): Boolean {
        // 呼叫底層方法刪除文件
        val result: Boolean = firestoreRepo.deleteDocument(collectionName, id)  // Boolean：操作是否成功
        return result
    }
}
