package com.example.my_money.ui.register

import com.example.my_money.data.models.PasswordType

data class RegisterUiState(

    val account: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordType: PasswordType = PasswordType.PLAIN,

    val isLoading: Boolean = false,

    val error: String? = null,
    val successMessage: String? = null,

    val accountError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,

    val registrationSuccess: Boolean = false
)
