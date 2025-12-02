package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

// ============================================================================
// 交易資料模型 (Transaction)
// ============================================================================
// 記帳應用程式的核心資料模型，代表每一筆收入或支出記錄
// 資料關聯：Transaction.categoryId → Category.id, Transaction.accountId → Account.id
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class Transaction(
    val id: String? = null,                                     // 交易唯一識別碼（Firestore 文件 ID）
    val userId: String = "",                                    // 使用者 ID，關聯到 User 表（用於多用戶隔離）
    val userAccount: String = "",                               // 使用者帳號（用於 Firestore 中顯示用戶帳號）
    val amount: Double,                                         // 交易金額（正數表示實際金額，符號由 type 決定）
    val type: TransactionType,                                  // 交易類型（收入或支出）
    val categoryId: String,                                     // 分類 ID，關聯到 Category 表
    val accountId: String? = null,                              // 帳戶 ID，關聯到 Account 表（null 表示未指定帳戶）
    val paymentMethod: PaymentMethod = PaymentMethod.Cash,      // 付款方式（現金、信用卡、電子支付等）
    val status: TransactionStatus = TransactionStatus.Cleared,  // 交易狀態（待處理、已結清、逾期、已取消）
    val date: Any = FieldValue.serverTimestamp(),               // 交易日期（Firestore 伺服器時間戳）
    val notes: String? = null,                                  // 交易備註（如商家名稱、交易說明等）
    val createdAt: Any = FieldValue.serverTimestamp(),          // 交易建立時間（Firestore 伺服器時間戳）
    val updatedAt: Any? = null                                  // 交易最後修改時間（null 表示未修改過）
) {
    // 轉換為 Firestore Map 格式（可選屬性僅在非 null 時添加）
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()
        
        map["userId"] = userId
        map["userAccount"] = userAccount
        map["amount"] = amount
        map["type"] = type.value
        map["categoryId"] = categoryId
        map["paymentMethod"] = paymentMethod.value
        map["status"] = status.value
        map["date"] = date
        map["createdAt"] = createdAt
        
        if (accountId != null) {
            map["accountId"] = accountId
        } else {
            map["accountId"] = ""
        }
        
        if (notes != null) {
            map["notes"] = notes
        } else {
            map["notes"] = ""
        }
        
        if (updatedAt != null) {
            map["updatedAt"] = updatedAt
        } else {
            map["updatedAt"] = ""
        }
        
        return map
    }

    companion object {
        // 從 Firestore Map 重建 Transaction 物件
        fun fromMap(id: String, data: Map<String, Any>): Transaction {
            return Transaction(
                id = id,
                userId = data["userId"] as? String ?: "",
                userAccount = data["userAccount"] as? String ?: "",
                amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,
                type = TransactionType.fromValue(data["type"] as? String),
                categoryId = data["categoryId"] as? String ?: "",
                accountId = data["accountId"] as? String,
                paymentMethod = PaymentMethod.fromValue(data["paymentMethod"] as? String),
                status = TransactionStatus.fromValue(data["status"] as? String),
                date = data["date"] ?: FieldValue.serverTimestamp(),
                notes = data["notes"] as? String,
                createdAt = data["createdAt"] ?: FieldValue.serverTimestamp(),
                updatedAt = data["updatedAt"]
            )
        }
    }
}

// ============================================================================
// 交易類型 (TransactionType)
// ============================================================================
// 收入/支出
// ============================================================================
//** fromValue()            - 從字串值轉換為 TransactionType
//** values()               - 取得所有交易類型列表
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
// 付款方式 (PaymentMethod)
// ============================================================================
//** fromValue()            - 從字串值轉換為 PaymentMethod
//** values()               - 取得所有付款方式列表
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
        
        // 根據帳戶類型取得對應的支出方式
        fun getPaymentMethodsByAccountType(accountType: com.example.my_money.data.models.AccountType): List<PaymentMethod> {
            return when (accountType) {
                com.example.my_money.data.models.AccountType.Cash -> listOf(Cash)
                com.example.my_money.data.models.AccountType.Bank -> listOf(BankTransfer, Other)
                com.example.my_money.data.models.AccountType.CreditCard -> listOf(CreditCard, Other)
                com.example.my_money.data.models.AccountType.EWallet -> listOf(DigitalWallet, Other)
                com.example.my_money.data.models.AccountType.Other -> listOf(Cash, CreditCard, DigitalWallet, BankTransfer, Other)
            }
        }
        
        // 根據付款方式取得對應的帳戶類型列表
        fun getAccountTypesByPaymentMethod(paymentMethod: PaymentMethod): List<com.example.my_money.data.models.AccountType> {
            return when (paymentMethod) {
                Cash -> listOf(com.example.my_money.data.models.AccountType.Cash)
                CreditCard -> listOf(com.example.my_money.data.models.AccountType.CreditCard)
                DigitalWallet -> listOf(com.example.my_money.data.models.AccountType.EWallet)
                BankTransfer -> listOf(com.example.my_money.data.models.AccountType.Bank)
                Other -> com.example.my_money.data.models.AccountType.values() // 其他可以使用所有帳戶類型
            }
        }
    }
}

// ============================================================================
// 交易狀態 (TransactionStatus)
// ============================================================================
//** fromValue()            - 從字串值轉換為 TransactionStatus
//** values()               - 取得所有交易狀態列表
// ============================================================================
sealed class TransactionStatus(
    val value: String,
    val description: String
) {
    object Pending : TransactionStatus("PENDING", "待處理：尚未結清或確認")
    object Cleared : TransactionStatus("CLEARED", "已結清：已確認")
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
