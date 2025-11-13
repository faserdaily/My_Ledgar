package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

// ============================================================================
// 預算資料模型 (Budget Model)
// ============================================================================
// 代表使用者為特定類別設定的預算限制
//
// 設計原理：
// 1. 預算與類別關聯：一個類別可以設定一個預算
// 2. 支援不同期間：每日、每週、每月、每年
// 3. 可選的結束日期：允許自訂預算期間
//
// 使用場景：
// - 設定每月餐飲預算 5000 元
// - 設定每週交通預算 500 元
// - 追蹤預算使用情況，避免超支
//
// 資料關聯：
// Budget.categoryId → Category.id（多對一關係）
// 一個類別可以有多個不同期間的預算
// ============================================================================
data class Budget(
    val id: String? = null,                              // Firestore 文件 ID，新增時為 null
    val categoryId: String,                              // 目標類別 ID，參照 Category 集合
                                                         // 表示這個預算是針對哪個類別設定的
    val period: BudgetPeriod,                           // 期間類型：DAILY、WEEKLY、MONTHLY、YEARLY
                                                         // 決定預算的計算週期
    val amount: Double,                                  // 預算金額，必須為正數
    val spentAmount: Double = 0.0,                       // 已花費金額（系統可即時計算或同步更新）
    val remainingAmount: Double = amount - spentAmount,  // 剩餘金額，可於同步時計算
    val alertThreshold: Double? = null,                  // 提醒閾值：接近該金額時發出通知（例如 500 元或 10%）
    val startDate: Any = FieldValue.serverTimestamp(),  // 開始日期，預設為建立時間
                                                         // 型別為 Any，可能是 FieldValue 或 Timestamp
    val endDate: Any? = null,                            // 結束日期，可選
                                                         // null 表示使用預設期間（根據 period 計算）
                                                         // 例如：period 為 MONTHLY 時，自動計算月底
    val notes: String? = null                             // 備註，可選欄位
) {
    // 將 Budget 物件轉換為 Map，用於儲存到 Firestore
    // 原理：Firestore 需要基本型別，需要轉換物件
    // 空值處理：可選欄位為 null 時轉為空字串
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()  // MutableMap<String, Any>：可變的 Map，用於建立 Firestore 資料
        
        map["categoryId"] = categoryId
        map["period"] = period.value
        map["amount"] = amount
        map["spentAmount"] = spentAmount
        map["remainingAmount"] = remainingAmount
        map["startDate"] = startDate
        
        if (alertThreshold != null) {
            map["alertThreshold"] = alertThreshold
        } else {
            map["alertThreshold"] = ""
        }
        
        if (endDate != null) {
            map["endDate"] = endDate
        } else {
            map["endDate"] = ""
        }
        
        if (notes != null) {
            map["notes"] = notes
        } else {
            map["notes"] = ""
        }
        
        return map
    }

    // Companion Object：存放靜態方法
    companion object {
        // 從 Firestore 讀取的 Map 資料重建 Budget 物件
        // 原理：Firestore 返回 Map 格式，需要轉換回強型別物件
        //
        // 參數：
        //   - id: Firestore 文件 ID
        //   - data: Firestore 讀取的資料 Map
        //
        // 返回：重建的 Budget 物件
        //
        // 錯誤處理：
        //   - 型別轉換失敗時使用預設值
        //   - period 轉換失敗時預設為 MONTHLY（每月）
        fun fromMap(id: String, data: Map<String, Any>): Budget {
            // 提取基本數值，避免重複轉換
            val amount: Double = (data["amount"] as? Number)?.toDouble() ?: 0.0  // Double：預算金額
            val spentAmount: Double = (data["spentAmount"] as? Number)?.toDouble() ?: 0.0  // Double：已花費金額
            
            // 優先使用資料庫中的 remainingAmount，否則計算 amount - spentAmount
            val remainingAmount: Double = (data["remainingAmount"] as? Number)?.toDouble()  // Double：剩餘金額
                ?: (amount - spentAmount)
            
            val budget: Budget = Budget(  // Budget：重建的預算物件
                id = id,                                                       // 文件 ID
                categoryId = data["categoryId"] as? String ?: "",           // 類別 ID，必填
                period = BudgetPeriod.fromValue(                              // sealed class 轉換
                    data["period"] as? String
                ),
                amount = amount,                                               // 預算金額，預設為 0
                spentAmount = spentAmount,                                     // 已花費金額，預設為 0
                remainingAmount = remainingAmount,                             // 剩餘金額
                alertThreshold = (data["alertThreshold"] as? Number)?.toDouble(),
                startDate = data["startDate"] ?: FieldValue.serverTimestamp(), // 開始日期
                endDate = data["endDate"],                                    // 結束日期，可能為 null
                notes = data["notes"] as? String                              // 備註，可選
            )
            return budget
        }
    }
}

// ============================================================================
// 預算期間類型 sealed class (BudgetPeriod)
// ============================================================================
// 定義預算的計算週期，保留擴充彈性（例如季度、雙週等）
// ============================================================================
sealed class BudgetPeriod(
    val value: String,
    val description: String
) {
    object Daily : BudgetPeriod("DAILY", "每日：預算以天為單位計算，適合短期追蹤")
    object Weekly : BudgetPeriod("WEEKLY", "每週：預算以週為單位計算，適合規律性支出")
    object Monthly : BudgetPeriod("MONTHLY", "每月：預算以月為單位計算，最常見的預算類型")
    object Yearly : BudgetPeriod("YEARLY", "每年：預算以年為單位計算，適合長期規劃")

    companion object {
        fun fromValue(raw: String?): BudgetPeriod = when (raw?.uppercase()) {
            Daily.value -> Daily
            Weekly.value -> Weekly
            Yearly.value -> Yearly
            else -> Monthly
        }

        fun values(): List<BudgetPeriod> = listOf(Daily, Weekly, Monthly, Yearly)
    }
}
