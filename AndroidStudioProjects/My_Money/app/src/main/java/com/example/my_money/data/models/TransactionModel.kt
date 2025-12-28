package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

data class Transaction(
    val id: String? = null,
    val userId: String = "",
    val userAccount: String = "",
    val amount: Double,
    val type: TransactionType,
    val categoryId: String,
    val accountId: String? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.Cash,
    val status: TransactionStatus = TransactionStatus.Cleared,
    val date: Any = FieldValue.serverTimestamp(),
    val notes: String? = null,
    val createdAt: Any = FieldValue.serverTimestamp(),
    val updatedAt: Any? = null
) {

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

sealed class TransactionType(
    val value: String,
    val description: String
) {
    object Income : TransactionType("INCOME", "收入：增加資產的交易")
    object Expense : TransactionType("EXPENSE", "支出：減少資產的交易")

    companion object {
        fun fromValue(raw: String?): TransactionType = when (raw?.uppercase()) {
            Income.value -> Income
            else -> Expense
        }

        fun values(): List<TransactionType> = listOf(Income, Expense)
    }
}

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

        fun getPaymentMethodsByAccountType(accountType: com.example.my_money.data.models.AccountType): List<PaymentMethod> {
            return when (accountType) {
                com.example.my_money.data.models.AccountType.Cash -> listOf(Cash)
                com.example.my_money.data.models.AccountType.Bank -> listOf(BankTransfer, Other)
                com.example.my_money.data.models.AccountType.CreditCard -> listOf(CreditCard, Other)
                com.example.my_money.data.models.AccountType.EWallet -> listOf(DigitalWallet, Other)
                com.example.my_money.data.models.AccountType.Other -> listOf(Cash, CreditCard, DigitalWallet, BankTransfer, Other)
            }
        }

        fun getAccountTypesByPaymentMethod(paymentMethod: PaymentMethod): List<com.example.my_money.data.models.AccountType> {
            return when (paymentMethod) {
                Cash -> listOf(com.example.my_money.data.models.AccountType.Cash)
                CreditCard -> listOf(com.example.my_money.data.models.AccountType.CreditCard)
                DigitalWallet -> listOf(com.example.my_money.data.models.AccountType.EWallet)
                BankTransfer -> listOf(com.example.my_money.data.models.AccountType.Bank)
                Other -> com.example.my_money.data.models.AccountType.values()
            }
        }
    }
}

sealed class TransactionStatus(
    val value: String,
    val description: String
) {
    object Pending : TransactionStatus("PENDING", "待處理：尚未結清")
    object Cleared : TransactionStatus("CLEARED", "已結清：已確認")
    object Overdue : TransactionStatus("OVERDUE", "逾期：已超過應付款日")
    object Cancelled : TransactionStatus("CANCELLED", "已取消：交易作廢")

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
