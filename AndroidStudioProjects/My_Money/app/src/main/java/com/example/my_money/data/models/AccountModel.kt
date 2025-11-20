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
    // 帳戶唯一識別碼（Firestore 文件 ID）
    val id: String? = null,
    
    // 帳戶所有者的用戶 ID，用於多用戶隔離
    val userId: String,
    
    // 帳戶名稱（如「我的錢包」、「台新銀行」、「信用卡」等）
    val name: String,
    
    // 帳戶類型（現金、銀行帳戶、信用卡、電子支付等）
    val type: AccountType,
    
    // 帳戶餘額，用於追蹤資產或負債
    val balance: Double = 0.0,
    
    // 貨幣代碼（預設為新台幣 TWD）
    val currency: String = "TWD",
    
    // 信用額度（僅適用於信用卡帳戶，null 表示不適用）
    val creditLimit: Double? = null,
    
    // 帳單週期資訊（僅適用於信用卡帳戶，包含帳單日和繳款日）
    val billingCycle: BillingCycle? = null,
    
    // 是否隱藏此帳戶（隱藏後不顯示在帳戶列表中，但數據保留）
    val isHidden: Boolean = false,
    
    // 是否已關閉此帳戶（關閉後無法進行新交易，但歷史記錄保留）
    val isClosed: Boolean = false,
    
    // 帳戶備註（如銀行名稱、卡號末四碼、特殊說明等）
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
    // 帳單日（每月幾號出帳單，如 1-31）
    val statementDay: Int,
    
    // 繳款截止日（null 表示未設定，通常為帳單日後 20-25 天）
    val paymentDueDay: Int? = null,
    
    // 帳單週期長度（天數，null 表示預設 30 天）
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
