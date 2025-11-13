package com.example.my_money.data.repositories

import com.example.my_money.Logger
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.tasks.await

// ============================================================================
// Firestore 資料庫操作工具類別 (FirestoreRepository)
// ============================================================================
// 這是底層的資料庫操作類別，提供基本的 CRUD（Create, Read, Update, Delete）功能
//
// 設計原理：
// 1. 封裝 Firestore API，提供統一的介面
// 2. 使用 Coroutines 處理非同步操作，避免阻塞主執行緒
// 3. 統一錯誤處理，所有方法都使用 try-catch
// 4. 返回型別明確，成功/失敗都有對應的返回值
//
// 架構層次：
// FirestoreRepository (底層) → 各專用 Repository (中層) → ViewModel/UI (上層)
//
// 使用方式：
// 各專用 Repository（如 TransactionRepository）會使用這個類別進行資料操作
// 不建議直接在 UI 層使用，應該透過專用 Repository
// ============================================================================
class FirestoreRepository {
    // Firestore 資料庫實例
    // 原理：FirebaseFirestore.getInstance() 是單例模式
    // 確保整個應用程式使用同一個資料庫連線，節省資源
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()  // FirebaseFirestore：Firestore 資料庫實例

    // ========================================================================
    // 新增文件到指定集合
    // ========================================================================
    // 功能：在 Firestore 的指定集合中建立新文件
    //
    // 原理：
    // 1. Firestore 是 NoSQL 資料庫，資料組織為：集合(Collection) → 文件(Document)
    // 2. add() 方法會自動產生文件 ID（類似 UUID）
    // 3. 使用 await() 將非同步操作轉為同步，在 Coroutine 中執行
    //
    // 參數：
    //   - collection: 集合名稱（如 "transactions"、"categories"）
    //   - data: 要儲存的資料，必須是 Map<String, Any> 格式
    //
    // 返回：
    //   - String?: 成功時返回文件 ID，失敗時返回 null
    //
    // 錯誤處理：
    //   - 使用 try-catch 捕獲所有異常
    //   - 失敗時印出錯誤訊息（方便除錯），返回 null
    // ========================================================================
    suspend fun addDocument(collection: String, data: Map<String, Any>): String? {
        return try {
            // 取得指定集合的參考，然後新增文件
            // add() 是非同步操作，返回 Task<DocumentReference>
            val result: DocumentReference = db.collection(collection)  // DocumentReference：文件引用，包含文件 ID
                .add(data)
                .await()  // await() 會暫停 Coroutine，等待操作完成
            val documentId: String = result.id     // String：自動產生的文件 ID
            return documentId
        } catch (e: Exception) {
            // 錯誤處理：使用 Logger 記錄錯誤訊息
            Logger.log("新增文件失敗 [集合: $collection]: ${e.message}", tag = "FirestoreRepository")
            null  // 返回 null 表示失敗
        }
    }

    // ========================================================================
    // 讀取集合中的所有文件
    // ========================================================================
    // 功能：取得指定集合中的所有文件資料
    //
    // 原理：
    // 1. get() 方法會取得集合中所有文件
    // 2. 返回 List<Pair<String, Map<String, Any>>>
    //    - Pair 的第一個元素是文件 ID
    //    - Pair 的第二個元素是文件資料（Map 格式）
    // 3. 使用 Pair 是因為文件 ID 不在資料內，需要從文件路徑取得
    //
    // 參數：
    //   - collection: 集合名稱
    //
    // 返回：
    //   - List<Pair<String, Map<String, Any>>>: 文件列表
    //     每個元素是 (文件ID, 文件資料) 的配對
    //
    // 注意：
    //   - 如果集合很大，建議使用分頁查詢（此實作未包含）
    //   - 空集合時返回空列表
    // ========================================================================
    suspend fun getDocuments(collection: String): List<Pair<String, Map<String, Any>>> {
        return try {
            // 取得集合參考，然後查詢所有文件
            val result: QuerySnapshot = db.collection(collection)  // QuerySnapshot：查詢結果的類型
                .get()
                .await()  // 等待查詢完成
            
            // 將查詢結果轉換為 Pair 列表
            // document.id: 文件 ID（從文件路徑取得）
            // document.data: 文件資料（Map 格式），可能為 null
            val documents: List<Pair<String, Map<String, Any>>> = result.documents.map { document: QueryDocumentSnapshot ->  // QueryDocumentSnapshot：查詢結果中的單一文件
                Pair(document.id, document.data ?: emptyMap())  // null 時使用空 Map
            }
            return documents
        } catch (e: Exception) {
            Logger.log("讀取文件列表失敗 [集合: $collection]: ${e.message}", tag = "FirestoreRepository")
            emptyList()  // 失敗時返回空列表
        }
    }

    // ========================================================================
    // 根據文件 ID 讀取單一文件
    // ========================================================================
    // 功能：根據文件 ID 取得單一文件的資料
    //
    // 原理：
    // 1. document(documentId) 指定要讀取的文件
    // 2. get() 取得文件資料
    // 3. 如果文件不存在，result.data 會是 null
    //
    // 參數：
    //   - collection: 集合名稱
    //   - documentId: 文件 ID
    //
    // 返回：
    //   - Map<String, Any>?: 文件資料，不存在時返回 null
    //
    // 使用場景：
    //   - 編輯現有資料時，需要先讀取原始資料
    //   - 驗證文件是否存在
    // ========================================================================
    suspend fun getDocument(collection: String, documentId: String): Map<String, Any>? {
        return try {
            // 取得指定文件的參考，然後讀取資料
            val result: DocumentSnapshot = db.collection(collection)  // DocumentSnapshot：文件快照，包含文件資料
                .document(documentId)
                .get()
                .await()
            val data: Map<String, Any>? = result.data  // Map<String, Any>?：文件資料，不存在時為 null
            return data
        } catch (e: Exception) {
            Logger.log("讀取文件失敗 [集合: $collection, ID: $documentId]: ${e.message}", tag = "FirestoreRepository")
            null  // 失敗時返回 null
        }
    }

    // ========================================================================
    // 更新文件
    // ========================================================================
    // 功能：更新指定文件的資料
    //
    // 原理：
    // 1. set() 方法會完全替換文件的資料（不是部分更新）
    // 2. 如果需要部分更新，應該使用 update() 方法（此實作未包含）
    // 3. 如果文件不存在，set() 會建立新文件
    //
    // 參數：
    //   - collection: 集合名稱
    //   - documentId: 文件 ID
    //   - data: 要更新的資料（完整的資料，不是差異）
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - set() 會覆蓋整個文件，確保傳入完整的資料
    //   - 建議在更新前先讀取原始資料，然後修改需要的欄位
    // ========================================================================
    suspend fun updateDocument(
        collection: String,
        documentId: String,
        data: Map<String, Any>
    ): Boolean {
        return try {
            // 取得指定文件的參考，然後更新資料
            db.collection(collection)
                .document(documentId)
                .set(data)  // set() 會完全替換文件資料
                .await()
            val success: Boolean = true  // Boolean：操作是否成功
            return success
        } catch (e: Exception) {
            Logger.log("更新文件失敗 [集合: $collection, ID: $documentId]: ${e.message}", tag = "FirestoreRepository")
            false  // 失敗時返回 false
        }
    }

    // ========================================================================
    // 刪除文件
    // ========================================================================
    // 功能：刪除指定集合中的文件
    //
    // 原理：
    // 1. delete() 方法會永久刪除文件
    // 2. 刪除後無法恢復（除非有備份）
    // 3. 刪除文件不會影響子集合（如果有巢狀結構）
    //
    // 參數：
    //   - collection: 集合名稱
    //   - documentId: 要刪除的文件 ID
    //
    // 返回：
    //   - Boolean: 成功時返回 true，失敗時返回 false
    //
    // 注意：
    //   - 刪除前應該確認沒有其他資料參照這個文件
    //   - 建議實作軟刪除（標記為已刪除，不實際刪除）
    // ========================================================================
    suspend fun deleteDocument(collection: String, documentId: String): Boolean {
        return try {
            // 取得指定文件的參考，然後刪除
            db.collection(collection)
                .document(documentId)
                .delete()  // 永久刪除文件
                .await()
            val success: Boolean = true  // Boolean：操作是否成功
            return success
        } catch (e: Exception) {
            Logger.log("刪除文件失敗 [集合: $collection, ID: $documentId]: ${e.message}", tag = "FirestoreRepository")
            false  // 失敗時返回 false
        }
    }

    // ========================================================================
    // 使用伺服器時間戳記
    // ========================================================================
    // 功能：取得 Firestore 伺服器時間戳記的 FieldValue
    //
    // 原理：
    // 1. FieldValue.serverTimestamp() 是 Firestore 的特殊值
    // 2. 儲存時 Firestore 會自動替換為伺服器的當前時間
    // 3. 優點：避免時區問題，確保時間準確性
    //
    // 返回：
    //   - FieldValue: Firestore 的時間戳記值
    //
    // 使用場景：
    //   - 記錄資料建立時間（createdAt）
    //   - 記錄資料更新時間（updatedAt）
    //   - 需要準確時間戳記的場合
    //
    // 注意：
    //   - 只能在寫入時使用，讀取時會是 Timestamp 型別
    //   - 伺服器時間可能與本地時間有差異
    // ========================================================================
    fun serverTimestamp(): FieldValue {
        val result: FieldValue = FieldValue.serverTimestamp()  // FieldValue：Firestore 的特殊值，代表伺服器時間戳記
        return result
    }
}
