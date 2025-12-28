package com.example.my_money.ui.calculator

data class CalculatorUiState(

    val equation: String = "",
    val result: String = "0",

    val previousValue: Double? = null,
    val currentOperation: String? = null,

    val isNewNumber: Boolean = true,
    val hasDecimal: Boolean = false
)
