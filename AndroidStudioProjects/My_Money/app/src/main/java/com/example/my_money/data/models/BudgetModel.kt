package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

// ============================================================================
// 預算資料模型 (Budget)
// ============================================================================
// 代表使用者為特定類別設定的預算限制
// 資料關聯：Budget.categoryId → Category.id（多對一）
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class Budget(
    val id: String? = null,                                     // 預算唯一識別碼（Firestore 文件 ID）
    val categoryId: String,                                     // 分類 ID，關聯到 Category 表
    val period: BudgetPeriod,                                   // 預算期間（每日、每週、每月、每年）
    val amount: Double,                                         // 預算金額（該期間內的預算上限）
    val spentAmount: Double = 0.0,                              // 已花費金額（該期間內已支出的總額）
    val remainingAmount: Double = amount - spentAmount,         // 剩餘金額（預算金額 - 已花費金額）
    val alertThreshold: Double? = null,                         // 警告閾值（百分比，如 80 表示花費達 80% 時發出警告，null 表示不設警告）
    val startDate: Any = FieldValue.serverTimestamp(),          // 預算開始日期（Firestore 伺服器時間戳）
    val endDate: Any? = null,                                   // 預算結束日期（null 表示無期限，Firestore 伺服器時間戳）
    val notes: String? = null                                   // 預算備註（如預算說明、特殊用途等）
) {
    // 驗證資料有效性
    init {
        require(amount > 0) { "預算金額必須為正數（> 0），目前值：$amount" }
        require(spentAmount >= 0) { "已花費金額不能為負數（>= 0），目前值：$spentAmount" }
    }
    
    // 轉換為 Firestore Map 格式（可選屬性僅在非 null 時添加）
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()
        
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

    companion object {
        // 從 Firestore Map 重建 Budget 物件
        fun fromMap(id: String, data: Map<String, Any>): Budget {
            val amount: Double = (data["amount"] as? Number)?.toDouble()
                ?: throw IllegalArgumentException("預算金額（amount）為必填欄位，且必須為正數")
            val spentAmount: Double = (data["spentAmount"] as? Number)?.toDouble() ?: 0.0
            val remainingAmount: Double = (data["remainingAmount"] as? Number)?.toDouble()
                ?: (amount - spentAmount)
            
            return Budget(
                id = id,
                categoryId = data["categoryId"] as? String ?: "",
                period = BudgetPeriod.fromValue(data["period"] as? String),
                amount = amount,
                spentAmount = spentAmount,
                remainingAmount = remainingAmount,
                alertThreshold = (data["alertThreshold"] as? Number)?.toDouble(),
                startDate = data["startDate"] ?: FieldValue.serverTimestamp(),
                endDate = data["endDate"],
                notes = data["notes"] as? String
            )
        }
    }
}

// ============================================================================
// 預算期間類型 (BudgetPeriod)
// ============================================================================
//** fromValue()            - 從字串值轉換為 BudgetPeriod
//** values()               - 取得所有預算期間類型列表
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
