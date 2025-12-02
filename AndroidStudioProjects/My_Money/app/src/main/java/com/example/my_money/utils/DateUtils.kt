package com.example.my_money.utils

import com.google.firebase.Timestamp

/**
 * 日期轉換工具類
 * 
 * 功能：提供統一的日期轉換方法，避免在多處重複實現相同的邏輯
 */
object DateUtils {
    /**
     * 將 Firestore 日期轉換為 Long 時間戳
     * 
     * @param dateValue Firestore 日期值（可能是 Long、Timestamp 或其他類型）
     * @return Long 時間戳（毫秒），如果無法轉換則返回當前時間
     */
    fun convertDateToLong(dateValue: Any): Long {
        return when (dateValue) {
            is Long -> dateValue
            is Timestamp -> dateValue.toDate().time
            else -> System.currentTimeMillis()
        }
    }
}

