package com.example.my_money.data.repositories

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
        try {
            // 取得現有類別（已去重）
            val existingCategories: List<Category> = categoryRepository.getAllCategories()
            
            // 建立現有類別的鍵值集合（名稱 + 類型）
            val existingKeys: Set<Pair<String, TransactionType>> = existingCategories.map { category: Category ->
                Pair(category.name, category.type)
            }.toSet()
            
            // 新增支出類別（只新增不存在的）
            expenseCategories.forEach { category: Category ->
                val key: Pair<String, TransactionType> = Pair(category.name, category.type)
                if (!existingKeys.contains(key)) {
                    val result: String? = categoryRepository.addCategory(category)
                }
            }
            
            // 新增收入類別（只新增不存在的）
            incomeCategories.forEach { category: Category ->
                val key: Pair<String, TransactionType> = Pair(category.name, category.type)
                if (!existingKeys.contains(key)) {
                    val result: String? = categoryRepository.addCategory(category)
                }
            }
        } catch (e: Exception) {
        }
    }
}
