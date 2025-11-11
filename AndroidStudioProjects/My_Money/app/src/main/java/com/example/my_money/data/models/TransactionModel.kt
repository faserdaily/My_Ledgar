package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

// We use Kotlin sealed classes to represent controlled vocabulary values (如交易類型、付款方式),
// because sealed classes能保留類別階層與自訂屬性，同時維持編譯期型別安全與可擴充性。

// ============================================================================
// 交易資料模型 (Transaction Model)
// ============================================================================
// 這是記帳應用程式的核心資料模型，代表每一筆收入或支出記錄
//
// 設計原理：
// 1. 使用關聯式設計：categoryId 和 accountId 參照其他集合
//    優點：避免資料重複，類別或帳戶更新時不需要更新所有交易
// 2. 時間戳記使用 FieldValue.serverTimestamp()，由 Firestore 伺服器產生
//    優點：避免時區問題，確保時間準確性
// 3. 加入付款方式、狀態、附件等欄位，支援更複雜的記帳情境（信用卡、電子支付、憑證存檔）
//
// 資料流程：
// 新增交易 → toMap() → Firestore → fromMap() → 顯示在 UI
// ============================================================================
data class Transaction(
    val id: String? = null,                              // Firestore 文件 ID，新增時為 null
    val amount: Double,                                  // 交易金額，必須為正數（正負由 type 決定）
    val type: TransactionType,                           // 交易類型：INCOME（收入）或 EXPENSE（支出）
    val categoryId: String,                             // 類別 ID，參照 Category 集合中的文件
                                                         // 使用 ID 而非物件，避免巢狀結構，符合 Firestore 設計
    val accountId: String? = null,                       // 帳戶 ID，參照 Account 集合（可選）
                                                         // 可選原因：某些交易可能不屬於特定帳戶
    val paymentMethod: PaymentMethod = PaymentMethod.Cash, // 付款方式，用於後續統計（現金、信用卡、電子支付等）
    val status: TransactionStatus = TransactionStatus.Cleared, // 交易狀態，支援信用卡帳單、待入帳等情境
    val date: Any = FieldValue.serverTimestamp(),       // 交易日期，使用伺服器時間戳記
                                                         // 型別為 Any 因為可能是 FieldValue 或 Timestamp
                                                         // FieldValue：新增時使用，Firestore 會轉換為 Timestamp
                                                         // Timestamp：讀取時 Firestore 返回的型別
    val notes: String? = null,                           // 備註，可選欄位
    val attachments: List<Attachment> = emptyList(),     // 憑證附件（照片、收據、發票等）的描述資訊
    val createdAt: Any = FieldValue.serverTimestamp(), // 建立時間，自動記錄資料建立時間
    val updatedAt: Any? = null                           // 更新時間，null 表示尚未更新過
) {
    // 將 Transaction 物件轉換為 Map，用於儲存到 Firestore
    // 原理：Firestore 是 NoSQL 資料庫，只支援基本型別和巢狀結構
    // 需要將 Kotlin 物件轉換為 Firestore 可接受的格式
    fun toMap(): Map<String, Any> {
        return mapOf(
            "amount" to amount,                          // Double 型別，Firestore 原生支援
            "type" to type.value,                        // sealed class 轉為字串，保持資料一致性
            "categoryId" to categoryId,                 // String 型別，參照 Category 文件 ID
            "accountId" to (accountId ?: ""),            // 可選欄位，null 時轉為空字串
            "paymentMethod" to paymentMethod.value,      // 付款方式字串
            "status" to status.value,                    // 交易狀態字串
            "date" to date,                              // 可能是 FieldValue 或 Timestamp
            "notes" to (notes ?: ""),                    // 空值安全處理
            "attachments" to attachments.map { it.toMap() }, // 將附件轉為 Map 列表
            "createdAt" to createdAt,                    // 建立時間戳記
            "updatedAt" to (updatedAt ?: "")            // 更新時間，null 時轉為空字串
        )
    }

    // Companion Object：存放靜態方法，不需要實例即可呼叫
    companion object {
        // 從 Firestore 讀取的 Map 資料重建 Transaction 物件
        // 原理：Firestore 返回的資料是 Map<String, Any> 格式
        // 需要進行型別轉換和空值處理，確保資料正確性
        //
        // 參數：
        //   - id: Firestore 文件 ID（從文件路徑取得）
        //   - data: Firestore 讀取的資料 Map
        //
        // 返回：重建的 Transaction 物件
        //
        // 錯誤處理：
        //   - 型別轉換失敗時使用預設值，避免應用程式崩潰
        //   - 使用安全轉型（as?）和 Elvis 運算子（?:）處理空值
        fun fromMap(id: String, data: Map<String, Any>): Transaction {
            return Transaction(
                id = id,                                                       // 文件 ID
                amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,      // 支援 Int/Double，統一轉為 Double
                type = TransactionType.fromValue(data["type"] as? String),     // sealed class 轉換
                categoryId = data["categoryId"] as? String ?: "",             // 類別 ID，必填欄位
                accountId = data["accountId"] as? String,                     // 帳戶 ID，可選欄位
                paymentMethod = PaymentMethod.fromValue(data["paymentMethod"] as? String), // 付款方式還原
                status = TransactionStatus.fromValue(data["status"] as? String), // 狀態還原
                date = data["date"] ?: FieldValue.serverTimestamp(),         // 日期，預設使用伺服器時間
                notes = data["notes"] as? String,                             // 備註，可選
                attachments = (data["attachments"] as? List<*>)
                    ?.mapNotNull { Attachment.fromMap(it as? Map<String, Any>) }
                    ?: emptyList(),                                          // 附件列表
                createdAt = data["createdAt"] ?: FieldValue.serverTimestamp(), // 建立時間
                updatedAt = data["updatedAt"]                                  // 更新時間，可能為 null
            )
        }
    }
}

// ============================================================================
// 交易類型 sealed class (TransactionType)
// ============================================================================
// 定義交易的基本類型：收入或支出
//
// 設計考量：
// 1. 使用 sealed class 提供字串對應與描述，保留擴充彈性（可新增子類別）
// 2. 仍具備編譯期型別安全，避免錯誤輸入
// 3. 提供 fromValue() 方便與 Firestore 字串互轉
//
// 使用場景：
// - 篩選交易：只顯示收入或支出
// - 統計計算：分別計算總收入、總支出
// - UI 顯示：用不同顏色或圖示區分
// ============================================================================
sealed class TransactionType(
    val value: String,
    val description: String
) {
    object Income : TransactionType("INCOME", "收入：增加資產的交易，如薪資、獎金、投資收益")
    object Expense : TransactionType("EXPENSE", "支出：減少資產的交易，如餐飲、交通、購物")

    companion object {
        fun fromValue(raw: String?): TransactionType = when (raw?.uppercase()) {
            Income.value -> Income
            else -> Expense // 預設為支出，與原本行為一致
        }

        fun values(): List<TransactionType> = listOf(Income, Expense)
    }
}

// ============================================================================
// 付款方式 sealed class (PaymentMethod)
// ============================================================================
// 用於紀錄交易的付款方式，支援現金、信用卡、電子支付等
// ============================================================================
sealed class PaymentMethod(
    val value: String,
    val description: String
) {
    object Cash : PaymentMethod("CASH", "現金付款")
    object CreditCard : PaymentMethod("CREDIT_CARD", "信用卡付款")
    object DigitalWallet : PaymentMethod("DIGITAL_WALLET", "電子支付（如 Line Pay、Apple Pay）")
    object BankTransfer : PaymentMethod("BANK_TRANSFER", "銀行轉帳或匯款")
    object Other : PaymentMethod("OTHER", "其他付款方式")

    companion object {
        fun fromValue(raw: String?): PaymentMethod = when (raw?.uppercase()) {
            Cash.value -> Cash
            CreditCard.value -> CreditCard
            DigitalWallet.value -> DigitalWallet
            BankTransfer.value -> BankTransfer
            Other.value -> Other
            else -> Other
        }

        fun values(): List<PaymentMethod> = listOf(Cash, CreditCard, DigitalWallet, BankTransfer, Other)
    }
}

// ============================================================================
// 交易狀態 sealed class (TransactionStatus)
// ============================================================================
// 用於追蹤交易的生命週期，例如信用卡待入帳、已付款、逾期等
// ============================================================================
sealed class TransactionStatus(
    val value: String,
    val description: String
) {
    object Pending : TransactionStatus("PENDING", "待處理：尚未結清或確認")
    object Cleared : TransactionStatus("CLEARED", "已結清：已確認並入帳")
    object Overdue : TransactionStatus("OVERDUE", "逾期：已超過應付款日")
    object Cancelled : TransactionStatus("CANCELLED", "已取消：交易作廢或撤銷")

    companion object {
        fun fromValue(raw: String?): TransactionStatus = when (raw?.uppercase()) {
            Pending.value -> Pending
            Cleared.value -> Cleared
            Overdue.value -> Overdue
            Cancelled.value -> Cancelled
            else -> Cleared
        }

        fun values(): List<TransactionStatus> = listOf(Pending, Cleared, Overdue, Cancelled)
    }
}

// ============================================================================
// 附件資料類別 (Attachment)
// ============================================================================
// 用於描述交易相關的憑證，例如照片、收據、電子發票等
// - Firestore 中採用 Map 儲存 metadata，實際檔案可放在 Cloud Storage
// ============================================================================
data class Attachment(
    val id: String? = null,            // 附件 ID，可對應到雲端儲存的檔案名稱
    val name: String,                  // 顯示名稱，例如「午餐發票」
    val url: String,                   // 下載或預覽網址
    val mimeType: String? = null,      // MIME 類型，方便判斷顯示方式
    val sizeInBytes: Long? = null      // 檔案大小（Bytes），可用於顯示或限制
) {
    fun toMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "name" to name,
            "url" to url
        )
        id?.takeIf { it.isNotBlank() }?.let { map["id"] = it }
        mimeType?.takeIf { it.isNotBlank() }?.let { map["mimeType"] = it }
        sizeInBytes?.let { map["sizeInBytes"] = it }
        return map
    }

    companion object {
        fun fromMap(data: Map<String, Any>?): Attachment? {
            data ?: return null
            val name = data["name"] as? String ?: return null
            val url = data["url"] as? String ?: return null
            return Attachment(
                id = (data["id"] as? String)?.takeIf { it.isNotBlank() },
                name = name,
                url = url,
                mimeType = (data["mimeType"] as? String)?.takeIf { it.isNotBlank() },
                sizeInBytes = (data["sizeInBytes"] as? Number)?.toLong()
            )
        }
    }
}
