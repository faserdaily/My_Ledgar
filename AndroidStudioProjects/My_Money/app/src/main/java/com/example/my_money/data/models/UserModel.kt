package com.example.my_money.data.models

enum class PasswordType {
    PLAIN,
    ENCRYPTED
}

data class User(
    val id: String? = null,
    val account: String,
    val password: String,
    val passwordType: PasswordType = PasswordType.PLAIN
) {

    fun toMap(): Map<String, Any> = mapOf(
        "account" to account,
        "password" to password,
        "passwordType" to passwordType.name
    )

    companion object {

        fun fromMap(id: String, data: Map<String, Any>): User {

            val passwordTypeStr = data["passwordType"] as? String ?: "PLAIN"
            val passwordType = try {
                PasswordType.valueOf(passwordTypeStr)
            } catch (e: IllegalArgumentException) {
                PasswordType.PLAIN
            }

            return User(
                id = id,
                account = data["account"] as? String ?: "",
                password = data["password"] as? String ?: "",
                passwordType = passwordType
            )
        }
    }
}
