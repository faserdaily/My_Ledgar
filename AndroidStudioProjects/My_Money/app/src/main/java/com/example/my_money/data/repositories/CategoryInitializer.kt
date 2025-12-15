package com.example.my_money.data.repositories

import com.example.my_money.data.models.Category
import com.example.my_money.data.models.TransactionType

// ============================================================================
// DefaultCategories
// ============================================================================
// 硬編碼預設類別（方案 2：在代碼中固定定義）
// 設計原理：
// 1. 預設類別直接在代碼中定義，無需資料庫查詢
// 2. 交易時直接使用這些類別，速度快
// 3. 簡單清晰，易於維護
// ============================================================================
object DefaultCategories {
    // 支出類別列表（直接定義，無需初始化）
    val EXPENSE_CATEGORIES: List<Category> = listOf(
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
    
    // 收入類別列表（直接定義，無需初始化）
    val INCOME_CATEGORIES: List<Category> = listOf(
        Category(name = "薪資", type = TransactionType.Income, sortOrder = 1),
        Category(name = "獎金", type = TransactionType.Income, sortOrder = 2),
        Category(name = "投資收益", type = TransactionType.Income, sortOrder = 3),
        Category(name = "兼職收入", type = TransactionType.Income, sortOrder = 4),
        Category(name = "租賃收入", type = TransactionType.Income, sortOrder = 5),
        Category(name = "利息收入", type = TransactionType.Income, sortOrder = 6),
        Category(name = "禮金", type = TransactionType.Income, sortOrder = 7),
        Category(name = "其他收入", type = TransactionType.Income, sortOrder = 8)
    )
    
    // 取得指定類型的類別列表
    fun getCategoriesByType(type: TransactionType): List<Category> {
        return when (type) {
            TransactionType.Expense -> EXPENSE_CATEGORIES
            TransactionType.Income -> INCOME_CATEGORIES
        }
    }
    
    // 取得所有類別（支出 + 收入）
    fun getAllCategories(): List<Category> {
        return EXPENSE_CATEGORIES + INCOME_CATEGORIES
    }
}
