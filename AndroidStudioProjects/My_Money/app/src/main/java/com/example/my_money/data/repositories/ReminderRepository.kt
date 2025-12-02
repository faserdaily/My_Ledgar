package com.example.my_money.data.repositories

import com.example.my_money.data.models.Reminder
import com.example.my_money.data.models.ReminderStatus

// ============================================================================
// 提醒專用的 Repository (ReminderRepository)
// ============================================================================
// 封裝提醒資料的 CRUD 操作，支援帳單提醒、待付款通知等功能
// ============================================================================
//** addReminder()              - 新增提醒
//** getAllReminders()          - 取得所有提醒
//** getRemindersByStatus()     - 根據狀態取得提醒（客戶端篩選）
//** getRemindersByTransaction() - 根據交易 ID 取得提醒（客戶端篩選）
//** getRemindersByAccount()    - 根據帳戶 ID 取得提醒（客戶端篩選）
//** getReminder()              - 根據 ID 取得單一提醒
//** updateReminder()           - 更新提醒（reminder.id 不能為 null）
//** deleteReminder()           - 刪除提醒
// ============================================================================
class ReminderRepository {
    private val firestoreRepoReminder: FirestoreRepository = FirestoreRepository()
    private val collectionName: String = "reminders"

    // 新增提醒
    suspend fun addReminder(reminder: Reminder): String? {
        val data: Map<String, Any> = reminder.toMap()
        return firestoreRepoReminder.addDocument(collectionName, data)
    }

    // 取得所有提醒
    suspend fun getAllReminders(): List<Reminder> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepoReminder.getDocuments(collectionName)
        return documents.map { (id: String, data: Map<String, Any>) ->
            Reminder.fromMap(id, data)
        }
    }

    // 根據狀態取得提醒（客戶端篩選）
    suspend fun getRemindersByStatus(status: ReminderStatus): List<Reminder> {
        return getAllReminders().filter { it.status == status }
    }

    // 根據交易 ID 取得提醒（客戶端篩選）
    suspend fun getRemindersByTransaction(transactionId: String): List<Reminder> {
        return getAllReminders().filter { it.transactionId == transactionId }
    }

    // 根據帳戶 ID 取得提醒（客戶端篩選）
    suspend fun getRemindersByAccount(accountId: String): List<Reminder> {
        return getAllReminders().filter { it.accountId == accountId }
    }

    // 根據 ID 取得單一提醒
    suspend fun getReminder(id: String): Reminder? {
        val data: Map<String, Any>? = firestoreRepoReminder.getDocument(collectionName, id)
        if (data != null) {
            return Reminder.fromMap(id, data)
        } else {
            return null
        }
    }

    // 更新提醒（reminder.id 不能為 null）
    suspend fun updateReminder(reminder: Reminder): Boolean {
        return if (reminder.id != null) {
            val data: Map<String, Any> = reminder.toMap()
            firestoreRepoReminder.updateDocument(collectionName, reminder.id, data)
        } else {
            false
        }
    }

    // 刪除提醒
    suspend fun deleteReminder(id: String): Boolean {
        return firestoreRepoReminder.deleteDocument(collectionName, id)
    }
}

