package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

// ============================================================================
// 帳單提醒資料模型 (Reminder Model)
// ============================================================================
// 支援「待付款通知 / 帳單提醒」等功能，讓使用者在交易尚未結清時收到通知。
// 常見情境：
// 1. 信用卡帳單即將到期，提醒繳款
// 2. 分期付款下一期需繳款
// 3. 固定費用（房租、水電）需要提醒
//
// 設計原理：
// - 使用 transactionId / accountId 連結既有資料（可選）
// - remindAt 使用伺服器時間戳記，確保跨裝置的一致性
// - status 以 sealed class 表達提醒狀態（待處理、已完成、已過期）
// - createdAt / completedAt 記錄提醒生命週期
// ============================================================================
data class Reminder(
    val id: String? = null,                                 // Firestore 文件 ID，新增時為 null
    val title: String,                                      // 提醒標題（例如「信用卡帳單」）
    val message: String? = null,                            // 提醒內容補充訊息
    val transactionId: String? = null,                      // 關聯的交易 ID，可選
    val accountId: String? = null,                          // 關聯的帳戶 ID，可選
    val remindAt: Any = FieldValue.serverTimestamp(),       // 提醒時間（伺服器時間戳記或 Timestamp）
    val status: ReminderStatus = ReminderStatus.Open,       // 提醒狀態（預設待處理）
    val createdAt: Any = FieldValue.serverTimestamp(),      // 建立時間
    val completedAt: Any? = null                            // 完成時間（使用者處理提醒的時間）
) {
    // 將 Reminder 物件轉換為 Map
    // 原理：Firestore 僅能儲存基本型別或 Map，需要將資料模型展開
    // - 空字串代表未設定，可保持欄位存在以方便查詢
    // - remindAt/createdAt/ completedAt 可能是 FieldValue 或 Timestamp，Firestore 會自動轉換
    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()  // MutableMap<String, Any>：可變的 Map，用於建立 Firestore 資料
        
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
        // 將 Firestore 資料重建為 Reminder 物件
        // 原理：Firestore 讀取結果為 Map<String, Any>
        // - 使用 if 判斷避免空字串轉回有效字串
        // - 若時間戳記遺失，預設 fallback 為 serverTimestamp()
        // - status 使用 sealed class 的 fromValue() 轉換字串
        fun fromMap(id: String, data: Map<String, Any>): Reminder {
            val messageString: String? = data["message"] as? String  // String?：訊息字串，可能為 null
            val message: String? = if (messageString != null && messageString.isNotBlank()) messageString else null  // String?：處理後的訊息，空字串轉為 null
            
            val transactionIdString: String? = data["transactionId"] as? String  // String?：交易 ID 字串，可能為 null
            val transactionId: String? = if (transactionIdString != null && transactionIdString.isNotBlank()) transactionIdString else null  // String?：處理後的交易 ID，空字串轉為 null
            
            val accountIdString: String? = data["accountId"] as? String  // String?：帳戶 ID 字串，可能為 null
            val accountId: String? = if (accountIdString != null && accountIdString.isNotBlank()) accountIdString else null  // String?：處理後的帳戶 ID，空字串轉為 null
            
            val reminder: Reminder = Reminder(  // Reminder：重建的提醒物件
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
            return reminder
        }
    }
}

// ============================================================================
// 提醒狀態 sealed class (ReminderStatus)
// ============================================================================
// 描述提醒的處理狀態：待處理、已完成、已過期
// 設計原理：
// - 使用 sealed class 提供描述與 value 字串，維持型別安全
// - fromValue() 方便與 Firestore 字串互轉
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

