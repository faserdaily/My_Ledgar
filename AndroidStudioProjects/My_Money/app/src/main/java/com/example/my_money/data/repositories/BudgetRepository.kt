package com.example.my_money.data.repositories

import com.example.my_money.data.models.Budget
import com.example.my_money.data.models.BudgetPeriod

// ============================================================================
// 預算專用的 Repository (BudgetRepository)
// ============================================================================
// 封裝預算相關的所有資料操作
// 資料關聯：Budget.categoryId → Category.id（多對一）
// ============================================================================
//** addBudget()            - 新增預算
//** getAllBudgets()        - 取得所有預算
//** getBudgetsByCategory() - 根據類別 ID 取得預算（客戶端篩選）
//** getBudgetsByPeriod()   - 根據期間類型取得預算（客戶端篩選）
//** getBudget()            - 根據 ID 取得單一預算
//** updateBudget()         - 更新預算（budget.id 不能為 null）
//** deleteBudget()         - 刪除預算
// ============================================================================
class BudgetRepository {
    private val firestoreRepoBudget: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "budgets"

    // 新增預算
    suspend fun addBudget(budget: Budget): String? {
        val data: Map<String, Any> = budget.toMap()
        return firestoreRepoBudget.addDocument(collectionName, data)
    }

    // 取得所有預算
    suspend fun getAllBudgets(): List<Budget> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoBudget.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Budget.fromMap(id, data)
        }
    }

    // 根據類別 ID 取得預算（客戶端篩選）
    suspend fun getBudgetsByCategory(categoryId: String): List<Budget> {
        val allBudgets: List<Budget> = getAllBudgets()
        return allBudgets.filter { it.categoryId == categoryId }
    }

    // 根據期間類型取得預算（客戶端篩選）
    suspend fun getBudgetsByPeriod(period: BudgetPeriod): List<Budget> {
        val allBudgets: List<Budget> = getAllBudgets()
        return allBudgets.filter { it.period == period }
    }

    // 根據 ID 取得單一預算
    suspend fun getBudget(id: String): Budget? {
        val data: Map<String, Any>? = firestoreRepoBudget.getDocument(collectionName, id)
        if (data != null) {
            return Budget.fromMap(id, data)
        } else {
            return null
        }
    }

    // 更新預算（budget.id 不能為 null）
    suspend fun updateBudget(budget: Budget): Boolean {
        return if (budget.id != null) {
            val data: Map<String, Any> = budget.toMap()
            firestoreRepoBudget.updateDocument(collectionName, budget.id, data)
        } else {
            false
        }
    }

    // 刪除預算
    suspend fun deleteBudget(id: String): Boolean {
        return firestoreRepoBudget.deleteDocument(collectionName, id)
    }
}
