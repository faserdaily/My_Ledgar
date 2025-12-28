package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

data class Account(
    val id: String? = null,
    val userId: String,
    val name: String,
    val type: AccountType,
    val balance: Double = 0.0,
    val currency: String = "TWD",
    val creditLimit: Double? = null,
    val notes: String? = null,
    val createdAt: Any = FieldValue.serverTimestamp()
) {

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

        return map
    }

    companion object {

        fun fromMap(id: String, data: Map<String, Any>): Account {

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
                notes = data["notes"] as? String,
                createdAt = createdAtValue
            )
        }
    }
}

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
