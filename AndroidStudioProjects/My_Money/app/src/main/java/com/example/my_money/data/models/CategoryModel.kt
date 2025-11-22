package com.example.my_money.data.models

// ============================================================================
// 類別資料模型 (Category)
// ============================================================================
// 代表交易的分類，用於組織和統計不同類型的收支
// 資料關聯：Transaction.categoryId → Category.id（一對多）
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class Category(
    val id: String? = null,                 // 類別唯一識別碼（Firestore 文件 ID）
    val name: String,                       // 類別名稱（如「餐飲」、「交通」、「薪資」等）
    val type: TransactionType,              // 類別類型（收入或支出，決定此類別用於哪種交易）
    val icon: String? = null,               // 類別圖示（emoji 或圖示代碼，如 "🍽️" 表示餐飲）
    val color: String? = null,              // 類別顏色（十六進制顏色碼，如 "#FF5252"，用於 UI 顯示）
    val sortOrder: Int = 0                  // 排序順序（用於在 UI 中排列類別的顯示順序）
) {
    // 轉換為 Firestore Map 格式（可選屬性僅在非 null 時添加）
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()
        
        map["name"] = name
        map["type"] = type.value
        map["sortOrder"] = sortOrder
        
        if (icon != null) {
            map["icon"] = icon
        } else {
            map["icon"] = ""
        }
        
        if (color != null) {
            map["color"] = color
        } else {
            map["color"] = ""
        }
        
        return map
    }

    companion object {
        // 從 Firestore Map 重建 Category 物件
        fun fromMap(id: String, data: Map<String, Any>): Category {
            return Category(
                id = id,
                name = data["name"] as? String ?: "",
                type = TransactionType.fromValue(data["type"] as? String),
                icon = data["icon"] as? String,
                color = data["color"] as? String,
                sortOrder = (data["sortOrder"] as? Number)?.toInt() ?: 0
            )
        }
    }
}
