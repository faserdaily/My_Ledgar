package com.example.my_money.data.models

sealed class GoogleSignInResult {

    data class Success(
        val userId: String,
        val email: String,
        val displayName: String
    ) : GoogleSignInResult()

    data class Error(val message: String) : GoogleSignInResult()

    object Loading : GoogleSignInResult()
}
