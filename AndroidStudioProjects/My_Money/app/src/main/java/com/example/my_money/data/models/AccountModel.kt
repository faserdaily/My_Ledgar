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
// 3. balance 預設為 0.0，表示新帳戶初始餘額為零
// 4. notes 為可選，允許使用者添加額外說明
//
// 資料轉換：
// - toMap(): 將物件轉換為 Map，用於儲存到 Firestore
// - fromMap(): 從 Firestore 讀取的 Map 資料轉換回物件
// ============================================================================
data class Account(
    val id: String? = null,        // Firestore 文件 ID，新增時為 null，讀取時由 Firestore 自動填入
    val name: String,               // 帳戶名稱，例如："現金"、"台新銀行"、"信用卡"
    val type: AccountType,          // 帳戶類型，用於分類和篩選
    val balance: Double = 0.0,      // 目前餘額，預設為 0.0（新帳戶初始餘額）
    val notes: String? = null       // 備註資訊，可選欄位，用於記錄額外說明
) {
    // 將 Account 物件轉換為 Map<String, Any> 格式
    // 原理：Firestore 只能儲存基本型別和 Map，所以需要將物件轉換
    // 使用 mapOf() 建立不可變的 Map，確保資料一致性
    // 空值處理：notes 為 null 時轉為空字串，避免 Firestore 儲存 null 值
    fun toMap(): Map<String, Any> {
        return mapOf(
            "name" to name,                    // 直接對應，String 型別
            "type" to type.name,               // enum 轉為字串（如 "CASH"），Firestore 不支援 enum
            "balance" to balance,               // Double 型別，Firestore 支援
            "notes" to (notes ?: "")            // 空值安全處理：null 時轉為空字串
        )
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
            return Account(
                id = id,                                                       // 使用傳入的文件 ID
                name = data["name"] as? String ?: "",                         // 安全轉型，失敗時使用空字串
                type = AccountType.valueOf(data["type"] as? String ?: "CASH"), // enum 轉換，失敗時預設為 CASH
                balance = (data["balance"] as? Number)?.toDouble() ?: 0.0,     // 支援 Number 型別（Int/Double），轉為 Double
                notes = data["notes"] as? String                               // 可選欄位，null 時保持 null
            )
        }
    }
}

// ============================================================================
// 帳戶類型枚舉 (AccountType Enum)
// ============================================================================
// 定義所有支援的帳戶類型
// 使用 enum 可以：
// 1. 限制只能使用預定義的值，避免輸入錯誤
// 2. 提供型別安全，編譯時檢查
// 3. 方便在 UI 中顯示和篩選
//
// 設計考量：
// - 使用大寫命名符合 Kotlin enum 慣例
// - 每個值都有中文註解說明用途
// - OTHER 作為兜底選項，處理特殊情況
// ============================================================================
enum class AccountType {
    CASH,           // 現金：實體貨幣，最常見的帳戶類型
    BANK,           // 銀行帳戶：儲蓄帳戶、支票帳戶等
    CREDIT_CARD,    // 信用卡：需要追蹤信用額度和欠款
    E_WALLET,       // 電子支付：Line Pay、街口支付、悠遊卡等
    OTHER           // 其他：不屬於上述類型的特殊帳戶
}
