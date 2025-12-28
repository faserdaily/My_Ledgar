package com.example.my_money.utils

import java.security.MessageDigest

object PasswordUtils {

    fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(
        inputPassword: String,
        storedPassword: String,
        passwordType: com.example.my_money.data.models.PasswordType
    ): Boolean {
        return when (passwordType) {
            com.example.my_money.data.models.PasswordType.PLAIN -> {

                inputPassword == storedPassword
            }
            com.example.my_money.data.models.PasswordType.ENCRYPTED -> {

                hashPassword(inputPassword) == storedPassword
            }
        }
    }
}
