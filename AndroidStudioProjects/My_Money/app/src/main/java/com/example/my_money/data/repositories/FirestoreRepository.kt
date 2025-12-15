package com.example.my_money.data.repositories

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
// 底層資料庫操作類別，提供基本的 CRUD 功能
// 架構層次：FirestoreRepository (底層) → 各專用 Repository (中層) → ViewModel/UI (上層)
// 
// 設計原理：
// - 所有 Firestore 操作都集中在此類，便於統一管理和維護
// - 各專用 Repository（如 AccountRepository）調用此類的方法
// - 異常處理：所有操作都使用 try-catch，失敗時返回 null 或 false
// ============================================================================
//** addDocument()          - 新增文件到指定集合（返回文件 ID）✓ 必要
//** getDocument()          - 根據文件 ID 讀取單一文件✓ 必要
//** getDocuments()         - 讀取集合中的所有文件✓ 必要
//** updateDocument()       - 更新文件（完全替換）✓ 必要
//** deleteDocument()       - 刪除文件✓ 必要
//** serverTimestamp()      - 取得伺服器時間戳記✓ 必要
// ============================================================================
class FirestoreRepository {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    /**
     * 新增文件到指定集合
     * 
     * 功能說明：
     * - 將新文件添加到指定的集合中
     * - Firestore 會自動生成唯一的文件 ID
     * - 異常時返回 null
     * 
     * @param collection 集合名稱（例如："accounts"、"transactions"）
     * @param data 要存儲的數據（鍵值對）
     * @return 成功返回新文件的 ID，失敗返回 null
     */
    suspend fun addDocument(collection: String, data: Map<String, Any>): String? {
        return try {
            val result: DocumentReference = db.collection(collection)
                .add(data)
                .await()
            result.id
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 根據文件 ID 讀取單一文件
     * 
     * 功能說明：
     * - 根據指定的文件 ID 從集合中讀取單一文件
     * - 返回文件的數據（鍵值對）
     * - 異常或文件不存在時返回 null
     * 
     * @param collection 集合名稱
     * @param documentId 文件 ID
     * @return 文件數據，失敗返回 null
     */
    suspend fun getDocument(collection: String, documentId: String): Map<String, Any>? {
        return try {
            val result: DocumentSnapshot = db.collection(collection)
                .document(documentId)
                .get()
                .await()
            result.data
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 讀取集合中的所有文件
     * 
     * 功能說明：
     * - 一次性讀取整個集合中的所有文件
     * - 返回 List<Pair<文件ID, 文件數據>>
     * - 異常時返回空列表
     * - 注意：大集合可能很慢，建議在後台線程執行
     * 
     * @param collection 集合名稱
     * @return 所有文件的列表，每個元素是 (文件ID, 文件數據) 的配對
     */
    suspend fun getDocuments(collection: String): List<Pair<String, Map<String, Any>>> {
        return try {
            val result: QuerySnapshot = db.collection(collection)
                .get()
                .await()
            val documents = mutableListOf<Pair<String, Map<String, Any>>>()
            for (doc in result.documents) {
                val data = doc.data ?: emptyMap<String, Any>()
                documents.add(Pair(doc.id, data))
            }
            documents
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 更新文件（完全替換）
     * 
     * 功能說明：
     * - 用新數據完全替換指定文件的內容
     * - 不是部分更新，而是整個文件被覆蓋
     * - 異常時返回 false
     * 
     * @param collection 集合名稱
     * @param documentId 文件 ID
     * @param data 新的文件數據
     * @return 成功返回 true，失敗返回 false
     */
    suspend fun updateDocument(
        collection: String,
        documentId: String,
        data: Map<String, Any>
    ): Boolean {
        return try {
            db.collection(collection)
                .document(documentId)
                .set(data)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 刪除文件
     * 
     * 功能說明：
     * - 從集合中刪除指定的文件
     * - 刪除後無法恢復
     * - 異常時返回 false
     * 
     * @param collection 集合名稱
     * @param documentId 文件 ID
     * @return 成功返回 true，失敗返回 false
     */
    suspend fun deleteDocument(collection: String, documentId: String): Boolean {
        return try {
            db.collection(collection)
                .document(documentId)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 取得伺服器時間戳記
     * 
     * 功能說明：
     * - 返回 Firestore 伺服器的當前時間戳記
     * - 避免使用本地時間導致的時區問題
     * - 用於記錄創建時間、修改時間等
     * 
     * @return Firestore 伺服器時間戳記
     */
    fun serverTimestamp(): FieldValue {
        return FieldValue.serverTimestamp()
    }
}
