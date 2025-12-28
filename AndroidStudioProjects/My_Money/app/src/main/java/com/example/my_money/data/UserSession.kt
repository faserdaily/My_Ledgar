package com.example.my_money.data

object UserSession {

    var currentUserId: String = ""

    var currentUserAccount: String = ""

    fun setCurrentUser(userId: String, account: String) {
        currentUserId = userId
        currentUserAccount = account
    }

    fun clearCurrentUser() {
        currentUserId = ""
        currentUserAccount = ""
    }

    fun isUserLoggedIn(): Boolean {
        return currentUserId.isNotEmpty()
    }
}
