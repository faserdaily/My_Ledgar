package com.example.my_money.data.repositories

import com.example.my_money.Logger
import com.example.my_money.data.models.Category
import com.example.my_money.data.models.TransactionType

// ============================================================================
// CategoryInitializer
// ============================================================================
// 初始化預設類別資料
// 設計原理：
// 1. 在應用首次啟動時建立預設類別
// 2. 避免重複建立，檢查是否已存在
// 3. 提供支出和收入的常見類別
// ============================================================================
object CategoryInitializer {
    private val categoryRepository: CategoryRepository = CategoryRepository()
    
    // 支出類別列表
    private val expenseCategories: List<Category> = listOf(
        Category(name = "餐飲", type = TransactionType.Expense, sortOrder = 1),
        Category(name = "交通", type = TransactionType.Expense, sortOrder = 2),
        Category(name = "購物", type = TransactionType.Expense, sortOrder = 3),
        Category(name = "娛樂", type = TransactionType.Expense, sortOrder = 4),
        Category(name = "醫療", type = TransactionType.Expense, sortOrder = 5),
        Category(name = "教育", type = TransactionType.Expense, sortOrder = 6),
        Category(name = "住房", type = TransactionType.Expense, sortOrder = 7),
        Category(name = "水電", type = TransactionType.Expense, sortOrder = 8),
        Category(name = "通訊", type = TransactionType.Expense, sortOrder = 9),
        Category(name = "保險", type = TransactionType.Expense, sortOrder = 10)
    )
    
    // 收入類別列表
    private val incomeCategories: List<Category> = listOf(
        Category(name = "薪資", type = TransactionType.Income, sortOrder = 1),
        Category(name = "獎金", type = TransactionType.Income, sortOrder = 2),
        Category(name = "投資收益", type = TransactionType.Income, sortOrder = 3),
        Category(name = "兼職收入", type = TransactionType.Income, sortOrder = 4),
        Category(name = "租賃收入", type = TransactionType.Income, sortOrder = 5),
        Category(name = "利息收入", type = TransactionType.Income, sortOrder = 6),
        Category(name = "禮金", type = TransactionType.Income, sortOrder = 7),
        Category(name = "其他收入", type = TransactionType.Income, sortOrder = 8)
    )
    
    // 初始化類別
    suspend fun initializeCategories(): Unit {
        Logger.log("【初始化】開始初始化類別資料", tag = "CategoryInitializer")
        
        try {
            // 檢查是否已有類別
            val existingCategories: List<Category> = categoryRepository.getAllCategories()
            
            if (existingCategories.isNotEmpty()) {
                Logger.log("【初始化】類別資料已存在，共 ${existingCategories.size} 個類別，跳過初始化", tag = "CategoryInitializer")
                return
            }
            
            // 新增支出類別
            expenseCategories.forEach { category: Category ->
                val result: String? = categoryRepository.addCategory(category)
                if (result != null) {
                    Logger.log("【初始化】新增支出類別: ${category.name}", tag = "CategoryInitializer")
                }
            }
            
            // 新增收入類別
            incomeCategories.forEach { category: Category ->
                val result: String? = categoryRepository.addCategory(category)
                if (result != null) {
                    Logger.log("【初始化】新增收入類別: ${category.name}", tag = "CategoryInitializer")
                }
            }
            
            Logger.log("【初始化】類別初始化完成，共新增 ${expenseCategories.size + incomeCategories.size} 個類別", tag = "CategoryInitializer")
        } catch (e: Exception) {
            Logger.log("【初始化】類別初始化失敗: ${e.message}", tag = "CategoryInitializer")
        }
    }
}
