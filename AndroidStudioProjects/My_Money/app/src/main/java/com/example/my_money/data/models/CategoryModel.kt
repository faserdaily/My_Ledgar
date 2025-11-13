package com.example.my_money.data.models

// ============================================================================
// 類別資料模型 (Category Model)
// ============================================================================
// 代表交易的分類，用於組織和統計不同類型的收支
//
// 設計原理：
// 1. 類別與交易類型（收入/支出）分離，但有關聯
//    例如：餐飲類別只能用於支出，薪資類別只能用於收入
// 2. 使用 icon 和 color 提供視覺化識別，提升使用者體驗
// 3. id 為可選，新增時由 Firestore 自動產生
//
// 資料關聯：
// Transaction.categoryId → Category.id（一對多關係）
// 一個類別可以對應多筆交易
// ============================================================================
data class Category(
    val id: String? = null,                    // Firestore 文件 ID，新增時為 null
    val name: String,                          // 類別名稱，例如："餐飲"、"交通"、"薪資"
    val type: TransactionType,                 // 交易類型：INCOME 或 EXPENSE
                                               // 限制：餐飲類別只能用於支出，薪資類別只能用於收入
    val icon: String? = null,                  // 圖示名稱或資源 ID，可選
                                               // 例如："restaurant"、"car"、"salary"
                                               // 可用於顯示圖示，提升視覺識別度
    val color: String? = null,                 // 顏色代碼，可選
                                               // 格式：十六進位色碼，如 "#FF5722"（橘紅色）
                                               // 用於 UI 顯示，讓不同類別有視覺區分
    val sortOrder: Int = 0                     // 自訂排序權重，數值越小越優先顯示
) {
    // 將 Category 物件轉換為 Map，用於儲存到 Firestore
    // 原理：Firestore 不支援自訂物件，需要轉換為基本型別
    // 空值處理：可選欄位為 null 時轉為空字串，避免 Firestore 儲存 null
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()  // MutableMap<String, Any>：可變的 Map，用於建立 Firestore 資料
        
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

    // Companion Object：存放靜態方法
    companion object {
        // 從 Firestore 讀取的 Map 資料重建 Category 物件
        // 原理：Firestore 返回的資料是 Map 格式，需要轉換回強型別物件
        //
        // 參數：
        //   - id: Firestore 文件 ID
        //   - data: Firestore 讀取的資料 Map
        //
        // 返回：重建的 Category 物件
        //
        // 錯誤處理：
        //   - 型別轉換失敗時使用預設值
        //   - type 轉換失敗時預設為 EXPENSE（支出）
        fun fromMap(id: String, data: Map<String, Any>): Category {
            val category: Category = Category(  // Category：重建的類別物件
                id = id,                                                       // 文件 ID
                name = data["name"] as? String ?: "",                         // 類別名稱，預設空字串
                type = TransactionType.fromValue(                             // sealed class 轉換
                    data["type"] as? String
                ),
                icon = data["icon"] as? String,                               // 圖示，可選
                color = data["color"] as? String,                             // 顏色，可選
                sortOrder = (data["sortOrder"] as? Number)?.toInt() ?: 0      // 自訂排序，預設 0
            )
            return category
        }
    }
}
