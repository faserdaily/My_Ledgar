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
    val id: String? = null,
    val name: String,
    val type: TransactionType,
    val icon: String? = null,
    val color: String? = null,
    val sortOrder: Int = 0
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
