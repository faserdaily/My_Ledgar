package com.example.my_money.data.models

import com.google.firebase.firestore.FieldValue

// ============================================================================
// 交易資料模型 (Transaction Model)
// ============================================================================
// 這是記帳應用程式的核心資料模型，代表每一筆收入或支出記錄
//
// 設計原理：
// 1. 使用關聯式設計：categoryId 和 accountId 參照其他集合
//    優點：避免資料重複，類別或帳戶更新時不需要更新所有交易
// 2. 時間戳記使用 FieldValue.serverTimestamp()，由 Firestore 伺服器產生
//    優點：避免時區問題，確保時間準確性
// 3. id 為可選，新增時由 Firestore 自動產生
//
// 資料流程：
// 新增交易 → toMap() → Firestore → fromMap() → 顯示在 UI
// ============================================================================
data class Transaction(
    val id: String? = null,                              // Firestore 文件 ID，新增時為 null
    val amount: Double,                                  // 交易金額，必須為正數（正負由 type 決定）
    val type: TransactionType,                           // 交易類型：INCOME（收入）或 EXPENSE（支出）
    val categoryId: String,                             // 類別 ID，參照 Category 集合中的文件
                                                         // 使用 ID 而非物件，避免巢狀結構，符合 Firestore 設計
    val accountId: String? = null,                       // 帳戶 ID，參照 Account 集合（可選）
                                                         // 可選原因：某些交易可能不屬於特定帳戶
    val date: Any = FieldValue.serverTimestamp(),       // 交易日期，使用伺服器時間戳記
                                                         // 型別為 Any 因為可能是 FieldValue 或 Timestamp
                                                         // FieldValue：新增時使用，Firestore 會轉換為 Timestamp
                                                         // Timestamp：讀取時 Firestore 返回的型別
    val notes: String? = null,                           // 備註，可選欄位
    val createdAt: Any = FieldValue.serverTimestamp(), // 建立時間，自動記錄資料建立時間
    val updatedAt: Any? = null                           // 更新時間，null 表示尚未更新過
) {
    // 將 Transaction 物件轉換為 Map，用於儲存到 Firestore
    // 原理：Firestore 是 NoSQL 資料庫，只支援基本型別和巢狀結構
    // 需要將 Kotlin 物件轉換為 Firestore 可接受的格式
    fun toMap(): Map<String, Any> {
        return mapOf(
            "amount" to amount,                          // Double 型別，Firestore 原生支援
            "type" to type.name,                         // enum 轉為字串（"INCOME" 或 "EXPENSE"）
            "categoryId" to categoryId,                 // String 型別，參照 Category 文件 ID
            "accountId" to (accountId ?: ""),            // 可選欄位，null 時轉為空字串
            "date" to date,                              // 可能是 FieldValue 或 Timestamp
            "notes" to (notes ?: ""),                    // 空值安全處理
            "createdAt" to createdAt,                    // 建立時間戳記
            "updatedAt" to (updatedAt ?: "")            // 更新時間，null 時轉為空字串
        )
    }

    // Companion Object：存放靜態方法，不需要實例即可呼叫
    companion object {
        // 從 Firestore 讀取的 Map 資料重建 Transaction 物件
        // 原理：Firestore 返回的資料是 Map<String, Any> 格式
        // 需要進行型別轉換和空值處理，確保資料正確性
        //
        // 參數：
        //   - id: Firestore 文件 ID（從文件路徑取得）
        //   - data: Firestore 讀取的資料 Map
        //
        // 返回：重建的 Transaction 物件
        //
        // 錯誤處理：
        //   - 型別轉換失敗時使用預設值，避免應用程式崩潰
        //   - 使用安全轉型（as?）和 Elvis 運算子（?:）處理空值
        fun fromMap(id: String, data: Map<String, Any>): Transaction {
            return Transaction(
                id = id,                                                       // 文件 ID
                amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,      // 支援 Int/Double，統一轉為 Double
                type = TransactionType.valueOf(                               // enum 轉換
                    data["type"] as? String ?: "EXPENSE"                      // 預設為支出
                ),
                categoryId = data["categoryId"] as? String ?: "",             // 類別 ID，必填欄位
                accountId = data["accountId"] as? String,                     // 帳戶 ID，可選欄位
                date = data["date"] ?: FieldValue.serverTimestamp(),         // 日期，預設使用伺服器時間
                notes = data["notes"] as? String,                             // 備註，可選
                createdAt = data["createdAt"] ?: FieldValue.serverTimestamp(), // 建立時間
                updatedAt = data["updatedAt"]                                  // 更新時間，可能為 null
            )
        }
    }
}

// ============================================================================
// 交易類型枚舉 (TransactionType Enum)
// ============================================================================
// 定義交易的兩種基本類型：收入或支出
//
// 設計考量：
// 1. 使用 enum 確保型別安全，避免輸入錯誤字串
// 2. 簡化邏輯判斷，不需要字串比較
// 3. 方便未來擴充（如可新增 TRANSFER 轉帳類型）
//
// 使用場景：
// - 篩選交易：只顯示收入或支出
// - 統計計算：分別計算總收入、總支出
// - UI 顯示：用不同顏色或圖示區分
// ============================================================================
enum class TransactionType {
    INCOME,  // 收入：增加資產的交易，如薪資、獎金、投資收益
    EXPENSE  // 支出：減少資產的交易，如餐飲、交通、購物
}
