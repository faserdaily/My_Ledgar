package com.example.my_money.data.models

// ============================================================================
// 帳戶資料模型 (Account)
// ============================================================================
// 代表記帳應用程式中的帳戶實體（現金、銀行帳戶、信用卡等）
// 資料關聯：User.id → Account.userId（一對多）
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class Account(
    val id: String? = null,
    val userId: String,
    val name: String,
    val type: AccountType,
    val balance: Double = 0.0,
    val currency: String = "TWD",
    val creditLimit: Double? = null,
    val billingCycle: BillingCycle? = null,
    val isHidden: Boolean = false,
    val isClosed: Boolean = false,
    val notes: String? = null
) {
    // 轉換為 Firestore Map 格式（可選屬性僅在非 null 時添加）
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()
        
        map["userId"] = userId
        map["name"] = name
        map["type"] = type.value
        map["balance"] = balance
        map["currency"] = currency
        map["isHidden"] = isHidden
        map["isClosed"] = isClosed
        map["notes"] = (notes ?: "")
        
        if (creditLimit != null) {
            map["creditLimit"] = creditLimit
        }
        if (billingCycle != null) {
            map["billingCycle"] = billingCycle.toMap()
        }
        
        return map
    }

    companion object {
        // 從 Firestore Map 重建 Account 物件
        fun fromMap(id: String, data: Map<String, Any>): Account {
            return Account(
                id = id,
                userId = data["userId"] as? String ?: "",
                name = data["name"] as? String ?: "",
                type = AccountType.fromValue(data["type"] as? String),
                balance = (data["balance"] as? Number)?.toDouble() ?: 0.0,
                currency = data["currency"] as? String ?: "TWD",
                creditLimit = (data["creditLimit"] as? Number)?.toDouble(),
                billingCycle = BillingCycle.fromMap(data["billingCycle"] as? Map<String, Any>),
                isHidden = data["isHidden"] as? Boolean ?: false,
                isClosed = data["isClosed"] as? Boolean ?: false,
                notes = data["notes"] as? String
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
    object Cash : AccountType("CASH", "現金：實體貨幣，最常見的帳戶類型")
    object Bank : AccountType("BANK", "銀行帳戶：儲蓄帳戶、支票帳戶等")
    object CreditCard : AccountType("CREDIT_CARD", "信用卡：需要追蹤信用額度和帳單")
    object EWallet : AccountType("E_WALLET", "電子支付：Line Pay、街口支付、悠遊卡等")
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
    val statementDay: Int,
    val paymentDueDay: Int? = null,
    val cycleLengthInDays: Int? = null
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
