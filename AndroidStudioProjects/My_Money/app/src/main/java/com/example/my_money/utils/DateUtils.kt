package com.example.my_money.utils

import com.google.firebase.Timestamp

object DateUtils {

    fun convertDateToLong(dateValue: Any): Long {
        return when (dateValue) {
            is Long -> dateValue
            is Timestamp -> dateValue.toDate().time
            else -> System.currentTimeMillis()
        }
    }
}
