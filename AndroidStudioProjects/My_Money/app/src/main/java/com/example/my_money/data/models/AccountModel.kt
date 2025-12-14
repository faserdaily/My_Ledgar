package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

// ============================================================================
// 帳戶資料模型 (Account)
// ============================================================================
// 代表記帳應用程式中的帳戶實體種類（現金、銀行帳戶、信用卡等）
// 資料關聯：User.id → Account.userId（可一對多）
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class Account(
    val id: String? = null,                             // 帳戶唯一識別碼（Firestore 文件 ID）
    val userId: String,                                 // 帳戶所有者的用戶 ID，用於多用戶隔離
    val name: String,                                   // 帳戶名稱（如「我的錢包」、「台新銀行」、「信用卡」等）
    val type: AccountType,                              // 帳戶類型（現金、銀行帳戶、信用卡、電子支付等）
    val balance: Double = 0.0,                          // 帳戶餘額，用於追蹤資產
    val currency: String = "TWD",                       // 貨幣代碼（預設為新台幣 TWD）
    val creditLimit: Double? = null,                    // 信用額度（僅適用於信用卡帳戶，null 表示不適用）
    val billingCycle: BillingCycle? = null,             // 帳單週期資訊（僅適用於信用卡帳戶，包含帳單日和繳款日）
    val notes: String? = null,                          // 帳戶備註（如銀行名稱、卡號末四碼、特殊說明等）
    val createdAt: Any = FieldValue.serverTimestamp()   // 帳戶創建時間（只有此時間之後的交易才影響餘額）
) {
    // 轉換為 Firestore Map 格式
    fun toMap(): Map<String, Any> {

        val map: MutableMap<String, Any> = mutableMapOf()
        
        map["userId"] = userId
        map["name"] = name
        map["type"] = type.value
        map["balance"] = balance
        map["currency"] = currency
        map["notes"] = (notes ?: "Nu_ll")
        map["createdAt"] = createdAt
        
        if (creditLimit != null) {
            map["creditLimit"] = creditLimit
        }
        if (billingCycle != null) {
            map["billingCycle"] = billingCycle.toMap()
        }
        
        return map
    }

    companion object {
        // 從 Firestore Map 還原並重建 Account 物件
        fun fromMap(id: String, data: Map<String, Any>): Account {
            // 處理舊數據，舊的 Account 資料可能沒有 createdAt 欄位
            // 如果沒有 createdAt，使用當前時間
            val createdAtValue: Any = if (data.containsKey("createdAt")) {
                data["createdAt"]!!
            } else {
                System.currentTimeMillis()
            }
            
            return Account(
                id = id,
                userId = data["userId"] as? String ?: "",
                name = data["name"] as? String ?: "",
                type = AccountType.fromValue(data["type"] as? String),
                balance = (data["balance"] as? Number)?.toDouble() ?: 0.0,
                currency = data["currency"] as? String ?: "TWD",
                creditLimit = (data["creditLimit"] as? Number)?.toDouble(),
                billingCycle = BillingCycle.fromMap(data["billingCycle"] as? Map<String, Any>),
                notes = data["notes"] as? String,
                createdAt = createdAtValue
            )
        }
    }
}

// ============================================================================
// 帳戶類型 (AccountType)
// ============================================================================
//** fromValue()            - 從字串值轉換為 AccountType
//** values()               - 取得所有帳戶類型列表
// ============================================================================
sealed class AccountType(
    val value: String,
    val description: String
) {
    object Cash : AccountType("CASH", "現金")
    object Bank : AccountType("BANK", "銀行帳戶")
    object CreditCard : AccountType("CREDIT_CARD", "信用卡")
    object EWallet : AccountType("E_WALLET", "電子支付")
    object Other : AccountType("OTHER", "其他：不屬於上述類型的特殊帳戶")

    companion object {
        fun fromValue(raw: String?): AccountType = when (raw?.uppercase()) {
            Cash.value -> Cash
            Bank.value -> Bank
            CreditCard.value -> CreditCard
            EWallet.value -> EWallet
            Other.value -> Other
            else -> Other
        }

        fun values(): List<AccountType> = listOf(Cash, Bank, CreditCard, EWallet, Other)
    }
}

// ============================================================================
// 帳單週期 (BillingCycle)
// ============================================================================
// 用於信用卡或循環信用
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class BillingCycle(
    val statementDay: Int,                      // 帳單日（每月幾號出帳單，如 1-31）
    val paymentDueDay: Int? = null,             // 繳款截止日（null 表示未設定，通常為帳單日後 20-25 天）
    val cycleLengthInDays: Int? = null          // 帳單週期長度（天數，null 表示預設 30 天）
) {
        // 轉換為 Firestore Map 格式
        fun toMap(): Map<String, Any> {
            val map: MutableMap<String, Any> = mutableMapOf()
            
            map["statementDay"] = statementDay
            
            if(paymentDueDay != null) {
                map["paymentDueDay"] = paymentDueDay
            }

            if(cycleLengthInDays != null) {
                map["cycleLengthInDays"] = cycleLengthInDays
            }
            
            return map
        }

    companion object {
        fun fromMap(data: Map<String, Any>?): BillingCycle? {
            if (data == null) {
                return null
            }
            val statement: Int? = (data["statementDay"] as? Number)?.toInt()
            if (statement == null) {
                return null
            }
            val due: Int? = (data["paymentDueDay"] as? Number)?.toInt()
            val length: Int? = (data["cycleLengthInDays"] as? Number)?.toInt()
            return BillingCycle(statementDay = statement, paymentDueDay = due, cycleLengthInDays = length)
        }
    }
}
