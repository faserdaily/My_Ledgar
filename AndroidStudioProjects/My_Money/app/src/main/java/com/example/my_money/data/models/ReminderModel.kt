package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

// ============================================================================
// 帳單提醒資料模型 (Reminder)
// ============================================================================
// 支援待付款通知/帳單提醒功能（信用卡帳單、分期付款、固定費用等）
// ============================================================================
//** toMap()                - 將物件轉為Map
//** fromMap()              - 將Map轉為物件
// ============================================================================
data class Reminder(
    val id: String? = null,                                     // 提醒唯一識別碼（Firestore 文件 ID）
    val title: String,                                          // 提醒標題（如「信用卡帳單」、「房租繳款」等）
    val message: String? = null,                                // 提醒詳細訊息（如帳單金額、繳款方式等，null 表示無詳細訊息）
    val transactionId: String? = null,                          // 關聯的交易 ID（null 表示此提醒不關聯特定交易）
    val accountId: String? = null,                              // 關聯的帳戶 ID（null 表示此提醒不關聯特定帳戶）
    val remindAt: Any = FieldValue.serverTimestamp(),           // 提醒時間（Firestore 伺服器時間戳，用於排程提醒）
    val status: ReminderStatus = ReminderStatus.Open,           // 提醒狀態（待處理、已完成、逾期）
    val createdAt: Any = FieldValue.serverTimestamp(),          // 提醒建立時間（Firestore 伺服器時間戳）
    val completedAt: Any? = null                                // 提醒完成時間（null 表示未完成，Firestore 伺服器時間戳）
) {
    // 轉換為 Firestore Map 格式（可選屬性僅在非 null 時添加）
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()
        
        map["title"] = title
        map["remindAt"] = remindAt
        map["status"] = status.value
        map["createdAt"] = createdAt
        
        if (message != null) {
            map["message"] = message
        } else {
            map["message"] = ""
        }
        
        if (transactionId != null) {
            map["transactionId"] = transactionId
        } else {
            map["transactionId"] = ""
        }
        
        if (accountId != null) {
            map["accountId"] = accountId
        } else {
            map["accountId"] = ""
        }
        
        if (completedAt != null) {
            map["completedAt"] = completedAt
        } else {
            map["completedAt"] = ""
        }
        
        return map
    }

    companion object {
        // 從 Firestore Map 重建 Reminder 物件（空字串轉為 null）
        fun fromMap(id: String, data: Map<String, Any>): Reminder {
            val messageString: String? = data["message"] as? String
            val message: String? = if (messageString != null && messageString.isNotBlank()) messageString else null
            
            val transactionIdString: String? = data["transactionId"] as? String
            val transactionId: String? = if (transactionIdString != null && transactionIdString.isNotBlank()) transactionIdString else null
            
            val accountIdString: String? = data["accountId"] as? String
            val accountId: String? = if (accountIdString != null && accountIdString.isNotBlank()) accountIdString else null
            
            return Reminder(
                id = id,
                title = data["title"] as? String ?: "",
                message = message,
                transactionId = transactionId,
                accountId = accountId,
                remindAt = data["remindAt"] ?: FieldValue.serverTimestamp(),
                status = ReminderStatus.fromValue(data["status"] as? String),
                createdAt = data["createdAt"] ?: FieldValue.serverTimestamp(),
                completedAt = data["completedAt"]
            )
        }
    }
}

// ============================================================================
// 提醒狀態 (ReminderStatus)
// ============================================================================
//** fromValue()            - 從字串值轉換為 ReminderStatus
//** values()               - 取得所有提醒狀態列表
// ============================================================================
sealed class ReminderStatus(
    val value: String,
    val description: String
) {
    object Open : ReminderStatus("OPEN", "待處理：提醒尚未處理")
    object Completed : ReminderStatus("COMPLETED", "已完成：使用者已確認或處理")
    object Overdue : ReminderStatus("OVERDUE", "逾期：提醒時間已過但未處理")

    companion object {
        fun fromValue(raw: String?): ReminderStatus = when (raw?.uppercase()) {
            Completed.value -> Completed
            Overdue.value -> Overdue
            else -> Open
        }

        fun values(): List<ReminderStatus> = listOf(Open, Completed, Overdue)
    }
}

