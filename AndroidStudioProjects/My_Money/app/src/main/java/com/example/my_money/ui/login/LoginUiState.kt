package com.example.my_money.ui.login

data class LoginUiState(
    val account: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val loginError: String? = null,
    val isLoggingIn: Boolean = false,
    val showForgotPasswordDialog: Boolean = false,
    val forgotPasswordAccount: String = "",
    val forgotPasswordError: String? = null,
    val forgotPasswordSuccessMessage: String? = null,
    val isResettingPassword: Boolean = false,
    val showDeleteAllUsersDialog: Boolean = false,
    val isDeletingAllUsers: Boolean = false,
    val showSoftDeleteDialog: Boolean = false,
    val softDeleteAccount: String = "",
    val softDeleteError: String? = null,
    val softDeleteSuccessMessage: String? = null,
    val isSoftDeleting: Boolean = false,
    val isRestoring: Boolean = false
)
