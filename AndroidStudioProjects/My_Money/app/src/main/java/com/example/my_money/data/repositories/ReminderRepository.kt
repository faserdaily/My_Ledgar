package com.example.my_money.data.repositories

import com.example.my_money.data.models.Reminder
import com.example.my_money.data.models.ReminderStatus

// ============================================================================
// 提醒專用的 Repository (ReminderRepository)
// ============================================================================
// 封裝提醒資料的 CRUD 操作，支援帳單提醒、待付款通知等功能。
//
// 設計原理：
// 1. 透過 FirestoreRepository 處理底層 CRUD
// 2. 提供依狀態、依帳戶/交易過濾的查詢方法
// 3. 方便未來擴充，如加入推播或通知模組
// ============================================================================
// 主要方法：
//  - `addReminder()` - 新增提醒
//  - `getAllReminders()` - 取得所有提醒
//  - `getRemindersByStatus()` - 根據狀態取得提醒（待處理/已完成/逾期）
//  - `getRemindersByTransaction()` - 根據交易 ID 取得提醒
//  - `getRemindersByAccount()` - 根據帳戶 ID 取得提醒
//  - `getReminder()` - 根據 ID 取得單一提醒
//  - `updateReminder()` - 更新提醒
//  - `deleteReminder()` - 刪除提醒
// ============================================================================
class ReminderRepository {
    private val firestoreRepo: FirestoreRepository = FirestoreRepository()  // FirestoreRepository：底層資料庫操作類別
    private val collectionName: String = "reminders"  // String：集合名稱

    // 新增提醒
    // 功能：將 Reminder 物件寫入 Firestore
    // 原理：
    // - 轉換為 Map 後呼叫 FirestoreRepository.addDocument()
    // - Firestore 會自動產生文件 ID
    // 返回：成功時為文件 ID，失敗時為 null
    suspend fun addReminder(reminder: Reminder): String? {
        val data: Map<String, Any> = reminder.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
        val result: String? = firestoreRepo.addDocument(collectionName, data)  // String?：文件 ID，失敗時為 null
        return result
    }

    // 取得所有提醒
    // 功能：讀取集合中所有文件並轉換成 Reminder 物件列表
    // 原理：
    // - FirestoreRepository.getDocuments() 會傳回 Pair(id, data)
    // - 透過 Reminder.fromMap() 重建資料模型
    // 注意：若資料量大，建議改為使用分頁或查詢條件
    suspend fun getAllReminders(): List<Reminder> {
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepo.getDocuments(collectionName)  // List<Pair<String, Map<String, Any>>>：文件列表，每個元素是 (ID, 資料) 配對
        val result: List<Reminder> = documents.map { (id: String, data: Map<String, Any>) ->  // String：文件 ID，Map<String, Any>：文件資料
            Reminder.fromMap(id, data)
        }
        return result
    }

    // 依狀態篩選提醒
    // 功能：取得特定狀態（例如待處理）的提醒
    // 原理：目前採用客戶端篩選，後續可改為 Firestore where 條件
    suspend fun getRemindersByStatus(status: ReminderStatus): List<Reminder> {
        val result: List<Reminder> = getAllReminders().filter { it.status == status }  // List<Reminder>：符合條件的提醒列表
        return result
    }

    // 根據交易 ID 取得提醒
    // 功能：找到與特定交易相關的所有提醒（如同一筆分期付款）
    suspend fun getRemindersByTransaction(transactionId: String): List<Reminder> {
        val result: List<Reminder> = getAllReminders().filter { it.transactionId == transactionId }  // List<Reminder>：符合條件的提醒列表
        return result
    }

    // 根據帳戶 ID 取得提醒
    // 功能：找到同一帳戶（例如某張信用卡）下的所有提醒
    suspend fun getRemindersByAccount(accountId: String): List<Reminder> {
        val result: List<Reminder> = getAllReminders().filter { it.accountId == accountId }  // List<Reminder>：符合條件的提醒列表
        return result
    }

    // 取得單一提醒
    // 功能：讀取指定 ID 的提醒，若不存在則返回 null
    suspend fun getReminder(id: String): Reminder? {
        val data: Map<String, Any>? = firestoreRepo.getDocument(collectionName, id)  // Map<String, Any>?：文件資料，不存在時為 null
        if (data != null) {
            val result: Reminder = Reminder.fromMap(id, data)  // Reminder：重建的提醒物件
            return result
        } else {
            return null
        }
    }

    // 更新提醒
    // 功能：覆寫現有提醒資料（例如狀態改為已完成）
    // 原理：需要提醒具備 id 才能定位文件，否則返回 false
    suspend fun updateReminder(reminder: Reminder): Boolean {
        return if (reminder.id != null) {
            val data: Map<String, Any> = reminder.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
            firestoreRepo.updateDocument(collectionName, reminder.id, data)
        } else {
            false
        }
    }

    // 刪除提醒
    // 功能：從集合中移除指定 ID 的提醒
    // 使用情境：提醒完成且不需要保留歷史紀錄時
    suspend fun deleteReminder(id: String): Boolean {
        val result: Boolean = firestoreRepo.deleteDocument(collectionName, id)  // Boolean：操作是否成功
        return result
    }
}

