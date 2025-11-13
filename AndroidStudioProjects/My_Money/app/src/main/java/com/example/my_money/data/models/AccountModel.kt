package com.example.my_money.data.models

// ============================================================================
// 帳戶資料模型 (Account Model)
// ============================================================================
// 這個資料類別代表記帳應用程式中的帳戶實體
// 帳戶是用來追蹤不同資金來源或存放位置（如現金、銀行帳戶、信用卡等）
//
// 設計原理：
// 1. 使用 data class 可以自動生成 equals(), hashCode(), toString() 等方法
// 2. id 為可選，因為新增時 Firestore 會自動產生 ID
// 3. userId 為必填，用於關聯帳戶與使用者，確保資料隔離
// 4. balance 預設為 0.0，表示新帳戶初始餘額為零
// 5. notes 為可選，允許使用者添加額外說明
//
// 資料關聯：
// User.id → Account.userId（一對多）
// 一個使用者可以有多個帳戶，每個帳戶屬於一個使用者
// Account.id → Transaction.accountId（一對多）
// 一個帳戶可以對應多筆交易
//
// 資料轉換：
// - toMap(): 將物件轉換為 Map，用於儲存到 Firestore
// - fromMap(): 從 Firestore 讀取的 Map 資料轉換回物件
// ============================================================================
data class Account(
    val id: String? = null,         // Firestore 文件 ID，新增時為 null，讀取時由 Firestore 自動填入
    val userId: String,             // 所屬使用者 ID，參照 User 集合，必填欄位
    val name: String,               // 帳戶名稱，例如："現金"、"台新銀行"、"信用卡"
    val type: AccountType,          // 帳戶類型，用於分類和篩選
    val balance: Double = 0.0,      // 目前餘額，預設為 0.0（新帳戶初始餘額）
    val currency: String = "TWD",   // 帳戶幣別，使用 ISO 4217 代碼（如 TWD、USD）
    val creditLimit: Double? = null,// 信用額度，信用卡或貸款帳戶使用，null 表示不適用
    val billingCycle: BillingCycle? = null, // 帳單週期資訊，用於信用卡或循環信用
    val isHidden: Boolean = false,  // 是否在一般 UI 中隱藏（例如歷史帳戶）
    val isClosed: Boolean = false,  // 帳戶是否已結清/停用
    val notes: String? = null       // 備註資訊，可選欄位，用於記錄額外說明
) {
    // 將 Account 物件轉換為 Map<String, Any> 格式
    // 原理：Firestore 只能儲存基本型別和 Map，所以需要將物件轉換
    // 使用 mapOf() 建立不可變的 Map，確保資料一致性
    // 空值處理：notes 為 null 時轉為空字串，避免 Firestore 儲存 null 值
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()  // MutableMap<String, Any>：可變的 Map，用於建立 Firestore 資料
        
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

    // Companion Object：類似 Java 的 static，用於存放不需要實例的方法
    // 這個方法用於從 Firestore 讀取的資料重建 Account 物件
    companion object {
        // 從 Map 資料重建 Account 物件
        // 原理：Firestore 讀取的資料是 Map 格式，需要轉換回強型別的物件
        // 參數：
        //   - id: Firestore 文件 ID（從文件路徑取得，不在資料內）
        //   - data: Firestore 讀取的資料 Map
        // 返回：重建的 Account 物件，如果資料格式錯誤會使用預設值
        fun fromMap(id: String, data: Map<String, Any>): Account {
            val account: Account = Account(  // Account：重建的帳戶物件
                id = id,                                                       // 使用傳入的文件 ID
                userId = data["userId"] as? String ?: "",                     // 使用者 ID，必填欄位
                name = data["name"] as? String ?: "",                         // 安全轉型，失敗時使用空字串
                type = AccountType.fromValue(data["type"] as? String),        // sealed class 轉換
                balance = (data["balance"] as? Number)?.toDouble() ?: 0.0,     // 支援 Number 型別（Int/Double），轉為 Double
                currency = data["currency"] as? String ?: "TWD",
                creditLimit = (data["creditLimit"] as? Number)?.toDouble(),
                billingCycle = BillingCycle.fromMap(data["billingCycle"] as? Map<String, Any>),
                isHidden = data["isHidden"] as? Boolean ?: false,
                isClosed = data["isClosed"] as? Boolean ?: false,
                notes = data["notes"] as? String                               // 可選欄位，null 時保持 null
            )
            return account
        }
    }
}

// ============================================================================
// 帳戶類型 sealed class (AccountType)
// ============================================================================
// 使用 sealed class 表達帳戶的類型，保留擴充彈性並提供描述資訊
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
// 帳單週期資料類別 (BillingCycle)
// ============================================================================
// 用於描述信用卡或循環信用的結帳日與繳款日設定
// - statementDay：結帳日（1~31）
// - paymentDueDay：繳款日（1~31，可選）
// - cycleLengthInDays：週期長度，部分金融機構採固定天數
// ============================================================================
data class BillingCycle(
    val statementDay: Int,
    val paymentDueDay: Int? = null,
    val cycleLengthInDays: Int? = null
) {
        fun toMap(): Map<String, Any> {
            val map: MutableMap<String, Any> = mutableMapOf()  // MutableMap<String, Any>：可變的 Map，用於建立 Firestore 資料
            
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
            val statement: Int? = (data["statementDay"] as? Number)?.toInt()  // Int?：結帳日，可能為 null
            if (statement == null) {
                return null
            }
            val due: Int? = (data["paymentDueDay"] as? Number)?.toInt()  // Int?：繳款日，可能為 null
            val length: Int? = (data["cycleLengthInDays"] as? Number)?.toInt()  // Int?：週期長度，可能為 null
            val billingCycle: BillingCycle = BillingCycle(statementDay = statement, paymentDueDay = due, cycleLengthInDays = length)  // BillingCycle：重建的帳單週期物件
            return billingCycle
        }
    }
}
