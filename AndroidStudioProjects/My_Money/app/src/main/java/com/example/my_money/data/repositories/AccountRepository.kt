package com.example.my_money.data.repositories

import com.example.my_money.data.models.Account
import com.example.my_money.data.models.AccountType

// ============================================================================
// 帳戶專用的 Repository (AccountRepository)
// ============================================================================
// 這是帳戶資料的專用 Repository，封裝了帳戶相關的所有資料操作
//
// 設計原理：
// 1. 封裝 FirestoreRepository，提供帳戶專用的方法
// 2. 處理資料轉換：Account 物件 ↔ Map
// 3. 提供查詢方法：根據使用者 ID、類型篩選
// 4. 提供餘額更新方法：方便更新帳戶餘額
//
// 資料關聯：
// User.id → Account.userId（一對多）
// 一個使用者可以有多個帳戶，每個帳戶屬於一個使用者
// Account.id → Transaction.accountId（一對多）
// 一個帳戶可以對應多筆交易
//
// 使用場景：
// - 管理帳戶（新增、編輯、刪除）
// - 查看特定使用者的帳戶列表
// - 更新帳戶餘額（當有交易發生時）
// ============================================================================
class AccountRepository {
    // Firestore 底層操作類別
    private val firestoreRepo: FirestoreRepository = FirestoreRepository()  // FirestoreRepository：底層資料庫操作類別
    
    // Firestore 集合名稱
    // 所有帳戶資料都儲存在 "accounts" 集合中
    private val collectionName: String = "accounts"  // String：集合名稱

    // ========================================================================
    // 新增一個帳戶
    // ========================================================================
    // 功能：在 Firestore 中建立新的帳戶
    //
    // 原理：
    // 1. 將 Account 物件轉換為 Map
    // 2. 呼叫 FirestoreRepository.addDocument() 儲存
    // 3. Firestore 自動產生文件 ID
    //
    // 參數：
    //   - account: Account 物件，包含帳戶資訊
    //     必須包含 userId（所屬使用者 ID），用於資料隔離
    //
    // 返回：
    //   - String?: 成功時返回文件 ID，失敗時返回 null
    //
    // 注意：
    //   - account.id 應該為 null（新增時）
    //   - account.userId 必須提供，用於關聯帳戶與使用者
    //   - balance 預設為 0.0，可以手動設定初始餘額
    // ========================================================================
    suspend fun addAccount(account: Account): String? {
        // 將 Account 物件轉換為 Map
        val data: Map<String, Any> = account.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
        // 新增文件並返回 ID
        val result: String? = firestoreRepo.addDocument(collectionName, data)  // String?：文件 ID，失敗時為 null
        return result
    }

    // ========================================================================
    // 取得所有帳戶
    // ========================================================================
    // 功能：取得 Firestore 中所有帳戶
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.getDocuments() 取得所有文件
    // 2. 將每個文件的 Map 資料轉換為 Account 物件
    // 3. 返回 Account 列表
    //
    // 返回：
    //   - List<Account>: 所有帳戶
    //
    // 使用場景：
    //   - 顯示帳戶列表
    //   - 用於下拉選單（選擇交易帳戶）
    // ========================================================================
    suspend fun getAllAccounts(): List<Account> {
        // 取得所有文件的資料
        val documents: List<Pair<String, Map<String, Any>>> = firestoreRepo.getDocuments(collectionName)  // List<Pair<String, Map<String, Any>>>：文件列表，每個元素是 (ID, 資料) 配對
        // 將每個文件轉換為 Account 物件
        val result: List<Account> = documents.map { (id: String, data: Map<String, Any>) ->  // String：文件 ID，Map<String, Any>：文件資料
            Account.fromMap(id, data)
        }
        return result
    }

    // ========================================================================
    // 根據使用者 ID 取得帳戶
    // ========================================================================
    // 功能：篩選出屬於指定使用者的所有帳戶
    //
    // 原理：
    // 1. 先取得所有帳戶
    // 2. 使用 filter() 篩選出 userId 符合的帳戶
    //
    // 參數：
    //   - userId: 使用者 ID（參照 User 集合）
    //
    // 返回：
    //   - List<Account>: 符合條件的帳戶列表
    //
    // 使用場景：
    //   - 顯示特定使用者的所有帳戶
    //   - 用於下拉選單（選擇交易帳戶）
    //   - 確保使用者只能看到自己的帳戶
    //
    // 注意：
    //   - 這是客戶端篩選，如果帳戶數量很大可能影響效能
    //   - 建議在 Firestore 使用查詢（where()）進行伺服器端篩選
    // ========================================================================
    suspend fun getAccountsByUserId(userId: String): List<Account> {
        // 取得所有帳戶
        val allAccounts: List<Account> = getAllAccounts()  // List<Account>：所有帳戶列表
        // 篩選出 userId 符合的帳戶
        val result: List<Account> = allAccounts.filter { it.userId == userId }  // List<Account>：符合條件的帳戶列表
        return result
    }

    // ========================================================================
    // 根據類型取得帳戶
    // ========================================================================
    // 功能：篩選出指定類型的帳戶
    //
    // 原理：
    // 1. 先取得所有帳戶
    // 2. 使用 filter() 篩選出 type 符合的帳戶
    //
    // 參數：
    //   - type: AccountType（CASH、BANK、CREDIT_CARD 等）
    //
    // 返回：
    //   - List<Account>: 符合條件的帳戶列表
    //
    // 使用場景：
    //   - 只顯示現金帳戶
    //   - 只顯示銀行帳戶
    //   - 分類顯示不同類型的帳戶
    //
    // 注意：
    //   - 這是客戶端篩選，如果帳戶數量很大可能影響效能
    //   - 建議在 Firestore 使用查詢（where()）進行伺服器端篩選
    // ========================================================================
    suspend fun getAccountsByType(type: AccountType): List<Account> {
        // 取得所有帳戶
        val allAccounts: List<Account> = getAllAccounts()  // List<Account>：所有帳戶列表
        // 篩選出 type 符合的帳戶
        val result: List<Account> = allAccounts.filter { it.type == type }  // List<Account>：符合條件的帳戶列表
        return result
    }

    // ========================================================================
    // 根據 ID 取得單一帳戶
    // ========================================================================
    // 功能：根據文件 ID 取得單一帳戶
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.getDocument() 取得文件資料
    // 2. 如果資料存在，轉換為 Account 物件
    // 3. 如果資料不存在，返回 null
    //
    // 參數：
    //   - id: 帳戶的文件 ID
    //
    // 返回：
    //   - Account?: 帳戶物件，不存在時返回 null
    //
    // 使用場景：
    //   - 編輯帳戶時，需要先讀取原始資料
    //   - 查看帳戶詳情
    //   - 驗證帳戶是否存在
    // ========================================================================
    suspend fun getAccount(id: String): Account? {
        // 取得文件資料
        val data: Map<String, Any>? = firestoreRepo.getDocument(collectionName, id)  // Map<String, Any>?：文件資料，不存在時為 null
        // 如果資料存在，轉換為 Account 物件
        if (data != null) {
            val result: Account = Account.fromMap(id, data)  // Account：重建的帳戶物件
            return result
        } else {
            return null
        }
    }

    // ========================================================================
    // 更新帳戶（包含餘額更新）
    // ========================================================================
    // 功能：更新現有帳戶
    //
    // 原理：
    // 1. 檢查 account.id 是否存在（必須有 ID 才能更新）
    // 2. 將 Account 物件轉換為 Map
    // 3. 呼叫 FirestoreRepository.updateDocument() 更新
    //
    // 參數：
    //   - account: Account 物件，必須包含 id
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - account.id 不能為 null
    //   - 可以更新任何欄位，包括餘額
    // ========================================================================
    suspend fun updateAccount(account: Account): Boolean {
        // 檢查是否有 ID
        return if (account.id != null) {
            // 轉換為 Map 並更新
            val data: Map<String, Any> = account.toMap()  // Map<String, Any>：Firestore 可接受的資料格式
            firestoreRepo.updateDocument(collectionName, account.id, data)
        } else {
            // 沒有 ID，無法更新
            false
        }
    }

    // ========================================================================
    // 更新帳戶餘額
    // ========================================================================
    // 功能：只更新帳戶的餘額欄位
    //
    // 原理：
    // 1. 先讀取現有帳戶資料（getAccount()）
    // 2. 使用 copy() 建立新物件，只修改 balance
    // 3. 呼叫 updateAccount() 更新
    //
    // 參數：
    //   - accountId: 帳戶的文件 ID
    //   - newBalance: 新的餘額值
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 使用場景：
    //   - 當有交易發生時，自動更新帳戶餘額
    //   - 手動調整帳戶餘額
    //
    // 注意：
    //   - 如果帳戶不存在，返回 false
    //   - 建議在交易發生時自動計算並更新餘額
    // ========================================================================
    suspend fun updateAccountBalance(accountId: String, newBalance: Double): Boolean {
        // 先讀取現有帳戶資料
        val account: Account? = getAccount(accountId)  // Account?：帳戶物件，不存在時為 null
        // 如果帳戶存在，更新餘額
        return if (account != null) {
            // 使用 copy() 建立新物件，只修改 balance
            val updatedAccount: Account = account.copy(balance = newBalance)  // Account：更新後的帳戶物件
            // 更新帳戶
            updateAccount(updatedAccount)
        } else {
            // 帳戶不存在，無法更新
            false
        }
    }

    // ========================================================================
    // 刪除帳戶
    // ========================================================================
    // 功能：刪除指定的帳戶
    //
    // 原理：
    // 1. 呼叫 FirestoreRepository.deleteDocument() 刪除文件
    // 2. 刪除是永久性的，無法恢復
    //
    // 參數：
    //   - id: 帳戶的文件 ID
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - 刪除前應該檢查是否有交易使用這個帳戶
    //   - 如果有交易使用，建議先提示使用者或禁止刪除
    //   - 可以考慮實作軟刪除（標記為已刪除，不實際刪除）
    // ========================================================================
    suspend fun deleteAccount(id: String): Boolean {
        // 呼叫底層方法刪除文件
        val result: Boolean = firestoreRepo.deleteDocument(collectionName, id)  // Boolean：操作是否成功
        return result
    }
}
