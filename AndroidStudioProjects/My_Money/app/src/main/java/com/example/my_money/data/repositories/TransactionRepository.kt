package com.example.my_money.data.repositories

import com.example.my_money.data.models.Transaction
import com.example.my_money.data.models.TransactionType

// ============================================================================
// 交易專用的 Repository (TransactionRepository)
// ============================================================================
// 這是交易資料的專用 Repository，封裝了交易相關的所有資料操作
//
// 設計原理：
// 1. 封裝 FirestoreRepository，提供交易專用的方法
// 2. 處理資料轉換：Transaction 物件 ↔ Map
// 3. 提供查詢方法：根據類別、帳戶、類型篩選
// 4. 自動處理時間戳記：更新時自動更新 updatedAt
//
// 架構層次：
// FirestoreRepository (底層) → TransactionRepository (中層) → ViewModel (上層)
//
// 使用方式：
// 在 ViewModel 中建立實例，然後呼叫對應的方法
// 所有方法都是 suspend 函數，需要在 Coroutine 中呼叫
// ============================================================================
class TransactionRepository {
    // Firestore 底層操作類別
    // 原理：使用組合模式，TransactionRepository 使用 FirestoreRepository
    // 優點：職責分離，TransactionRepository 專注於交易邏輯
    private val firestoreRepo: FirestoreRepository = FirestoreRepository()  // FirestoreRepository：底層資料庫操作類別
    
    // Firestore 集合名稱
    // 原理：所有交易資料都儲存在 "transactions" 集合中
    // Firestore 結構：transactions/{documentId}
    private val collectionName: String = "transactions"  // String：集合名稱

    // ========================================================================
    // 新增一筆交易
    // ========================================================================
    // 功能：在 Firestore 中建立新的交易記錄
    //
    // 原理：
    // 1. 將 Transaction 物件轉換為 Map（使用 toMap()）
    // 2. 呼叫 FirestoreRepository.addDocument() 儲存
    // 3. Firestore 自動產生文件 ID
    //
    // 參數：
    //   - transaction: Transaction 物件，包含所有交易資訊
    //
    // 返回：
    //   - String?: 成功時返回文件 ID，失敗時返回 null
    //
    // 注意：
    //   - transaction.id 應該為 null（新增時）
    //   - createdAt 會自動使用伺服器時間
    // ========================================================================
    suspend fun addTransaction(transaction: Transaction): String? {
        // 將 Transaction 物件轉換為 Map，Firestore 才能儲存
        val data: Map<String, Any> = transaction.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
        // 呼叫底層方法新增文件
        val result: String? = firestoreRepo.addDocument(collectionName, data)  // String?：文件 ID，失敗時為 null
        return result
    }

    // ========================================================================
    // 取得所有交易記錄
    // ========================================================================
    // 功能：取得 Firestore 中所有交易記錄
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.getDocuments() 取得所有文件
    // 2. 將每個文件的 Map 資料轉換為 Transaction 物件（使用 fromMap()）
    // 3. 返回 Transaction 列表
    //
    // 返回：
    //   - List<Transaction>: 所有交易記錄
    //
    // 注意：
    //   - 如果交易數量很大，建議實作分頁查詢
    //   - 可以考慮加入排序（如按日期降序）
    // ========================================================================
    suspend fun getAllTransactions(): List<Transaction> {
        // 取得所有文件的資料（包含 ID 和資料）
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepo.getDocuments(collectionName)  // List<Pair<String, Map<String, Any>>>：文件列表，每個元素是 (ID, 資料) 配對
        // 將每個文件轉換為 Transaction 物件
        // 使用解構：Pair(id, data) → id 和 data 分別使用
        val result: List<Transaction> = documents.map { (id: String, data: Map<String, Any>) ->  // String：文件 ID，Map<String, Any>：文件資料
            Transaction.fromMap(id, data)
        }
        return result
    }

    // ========================================================================
    // 根據類別 ID 取得交易
    // ========================================================================
    // 功能：篩選出屬於指定類別的所有交易
    //
    // 原理：
    // 1. 先取得所有交易（getAllTransactions()）
    // 2. 使用 filter() 篩選出 categoryId 符合的交易
    //
    // 參數：
    //   - categoryId: 類別 ID（參照 Category 集合）
    //
    // 返回：
    //   - List<Transaction>: 符合條件的交易列表
    //
    // 注意：
    //   - 這是客戶端篩選，如果交易量大可能影響效能
    //   - 建議在 Firestore 使用查詢（where()）進行伺服器端篩選
    // ========================================================================
    suspend fun getTransactionsByCategory(categoryId: String): List<Transaction> {
        // 取得所有交易
        val allTransactions: List<Transaction> = getAllTransactions()  // List<Transaction>：所有交易列表
        // 篩選出 categoryId 符合的交易
        // it.categoryId == categoryId: 比較字串是否相等
        val result: List<Transaction> = allTransactions.filter { it.categoryId == categoryId }  // List<Transaction>：符合條件的交易列表
        return result
    }

    // ========================================================================
    // 根據帳戶 ID 取得交易
    // ========================================================================
    // 功能：篩選出屬於指定帳戶的所有交易
    //
    // 原理：
    // 1. 先取得所有交易
    // 2. 使用 filter() 篩選出 accountId 符合的交易
    //
    // 參數：
    //   - accountId: 帳戶 ID（參照 Account 集合）
    //
    // 返回：
    //   - List<Transaction>: 符合條件的交易列表
    //
    // 使用場景：
    //   - 查看特定帳戶的所有交易記錄
    //   - 計算帳戶餘額變化
    // ========================================================================
    suspend fun getTransactionsByAccount(accountId: String): List<Transaction> {
        // 取得所有交易
        val allTransactions: List<Transaction> = getAllTransactions()  // List<Transaction>：所有交易列表
        // 篩選出 accountId 符合的交易
        // 注意：accountId 可能為 null，需要處理
        val result: List<Transaction> = allTransactions.filter { it.accountId == accountId }  // List<Transaction>：符合條件的交易列表
        return result
    }

    // ========================================================================
    // 根據類型取得交易（收入或支出）
    // ========================================================================
    // 功能：篩選出指定類型的所有交易（收入或支出）
    //
    // 原理：
    // 1. 先取得所有交易
    // 2. 使用 filter() 篩選出 type 符合的交易
    //
    // 參數：
    //   - type: TransactionType（INCOME 或 EXPENSE）
    //
    // 返回：
    //   - List<Transaction>: 符合條件的交易列表
    //
    // 使用場景：
    //   - 分別顯示收入和支出
    //   - 計算總收入或總支出
    // ========================================================================
    suspend fun getTransactionsByType(type: TransactionType): List<Transaction> {
        // 取得所有交易
        val allTransactions: List<Transaction> = getAllTransactions()  // List<Transaction>：所有交易列表
        // 篩選出 type 符合的交易
        val result: List<Transaction> = allTransactions.filter { it.type == type }  // List<Transaction>：符合條件的交易列表
        return result
    }

    // ========================================================================
    // 根據 ID 取得單一交易
    // ========================================================================
    // 功能：根據文件 ID 取得單一交易記錄
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.getDocument() 取得文件資料
    // 2. 如果資料存在，轉換為 Transaction 物件
    // 3. 如果資料不存在，返回 null
    //
    // 參數：
    //   - id: 交易的文件 ID
    //
    // 返回：
    //   - Transaction?: 交易物件，不存在時返回 null
    //
    // 使用場景：
    //   - 編輯交易時，需要先讀取原始資料
    //   - 查看交易詳情
    // ========================================================================
    suspend fun getTransaction(id: String): Transaction? {
        // 取得文件資料
        val data: Map<String, Any>? = firestoreRepo.getDocument(collectionName, id)  // Map<String, Any>?：文件資料，不存在時為 null
        // 如果資料存在，轉換為 Transaction 物件
        if (data != null) {
            val result: Transaction = Transaction.fromMap(id, data)  // Transaction：重建的交易物件
            return result
        } else {
            return null
        }
    }

    // ========================================================================
    // 更新交易（會自動更新 updatedAt 時間戳記）
    // ========================================================================
    // 功能：更新現有交易記錄
    //
    // 原理：
    // 1. 檢查 transaction.id 是否存在（必須有 ID 才能更新）
    // 2. 自動更新 updatedAt 為當前伺服器時間
    // 3. 將 Transaction 物件轉換為 Map
    // 4. 呼叫 FirestoreRepository.updateDocument() 更新
    //
    // 參數：
    //   - transaction: Transaction 物件，必須包含 id
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - transaction.id 不能為 null
    //   - updatedAt 會自動更新，不需要手動設定
    // ========================================================================
    suspend fun updateTransaction(transaction: Transaction): Boolean {
        // 檢查是否有 ID（沒有 ID 無法更新）
        return if (transaction.id != null) {
            // 建立新的 Transaction 物件，更新 updatedAt
            // copy() 是 data class 的方法，可以複製物件並修改部分欄位
            val updatedTransaction: Transaction = transaction.copy(  // Transaction：更新後的交易物件
                updatedAt = firestoreRepo.serverTimestamp()  // 自動更新時間戳記
            )
            // 轉換為 Map 並更新
            val data: Map<String, Any> = updatedTransaction.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
            firestoreRepo.updateDocument(collectionName, transaction.id, data)
        } else {
            // 沒有 ID，無法更新
            false
        }
    }

    // ========================================================================
    // 刪除交易
    // ========================================================================
    // 功能：刪除指定的交易記錄
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.deleteDocument() 刪除文件
    // 2. 刪除是永久性的，無法恢復
    //
    // 參數：
    //   - id: 交易的文件 ID
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - 刪除前應該確認使用者意圖
    //   - 可以考慮實作軟刪除（標記為已刪除，不實際刪除）
    // ========================================================================
    suspend fun deleteTransaction(id: String): Boolean {
        // 呼叫底層方法刪除文件
        val result: Boolean = firestoreRepo.deleteDocument(collectionName, id)  // Boolean：操作是否成功
        return result
    }
}
