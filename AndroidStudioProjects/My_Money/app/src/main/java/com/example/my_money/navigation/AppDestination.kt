package com.example.my_money.navigation

sealed class AppDestination(val route: String) {

    data object Login : AppDestination("login")
    data object Register : AppDestination("register")
    data object ForgotPassword : AppDestination("forgot_password")

    data object Home : AppDestination("home") {
        val routeWithArgs = route
    }
    data object Statistics : AppDestination("statistics")
    data object Budget : AppDestination("budget")
    data object Settings : AppDestination("settings")

    data object Calculator : AppDestination("calculator")

    data object Account : AppDestination("account")

    data object Transaction : AppDestination("transaction") {

        fun routeWithTransactionId(transactionId: String): String {
            return "$route/$transactionId"
        }
    }

    companion object {

        val authenticatedRoutes = listOf(
            Home.route,
            Statistics.route,
            Budget.route,
            Settings.route,
            Account.route,
            Transaction.route,
            Calculator.route
        )
    }
}
