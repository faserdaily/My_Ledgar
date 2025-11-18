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
// 底層資料庫操作類別，提供基本的 CRUD 功能
// 架構層次：FirestoreRepository (底層) → 各專用 Repository (中層) → ViewModel/UI (上層)
// ============================================================================
//** addDocument()          - 新增文件到指定集合（返回文件 ID）
//** getDocuments()         - 讀取集合中的所有文件（返回 Pair 列表）
//** getDocument()          - 根據文件 ID 讀取單一文件
//** updateDocument()       - 更新文件（完全替換）
//** deleteDocument()       - 刪除文件
//** serverTimestamp()      - 取得伺服器時間戳記
// ============================================================================
class FirestoreRepository {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    // 新增文件到指定集合（返回文件 ID）
    suspend fun addDocument(collection: String, data: Map<String, Any>): String? {
        return try {
            val result: DocumentReference = db.collection(collection)
                .add(data)
                .await()
            result.id
        } catch (e: Exception) {
            Logger.log("新增文件失敗 [集合: $collection]: ${e.message}", tag = "FirestoreRepository")
            null
        }
    }

    // 讀取集合中的所有文件（返回 Pair 列表：文件ID, 文件資料）
    suspend fun getDocuments(collection: String): List<Pair<String, Map<String, Any>>> {
        return try {
            val result: QuerySnapshot = db.collection(collection)
                .get()
                .await()
            val documents: List<DocumentSnapshot> = result.documents  // List<DocumentSnapshot>：查詢結果中的所有文件列表
            documents.map { document: DocumentSnapshot ->  // DocumentSnapshot：單一文件快照，包含文件 ID 和資料
                val documentId: String = document.id  // String：文件的唯一識別碼
                val documentData: Map<String, Any>? = document.data  // Map<String, Any>?：文件的資料內容（可能為 null）
                val documentDataNotNull: Map<String, Any> = documentData ?: emptyMap()  // Map<String, Any>：確保非 null 的資料內容
                Pair(documentId, documentDataNotNull)
            }
        } catch (e: Exception) {
            Logger.log("讀取文件列表失敗 [集合: $collection]: ${e.message}", tag = "FirestoreRepository")
            emptyList()
        }
    }

    // 根據文件 ID 讀取單一文件
    suspend fun getDocument(collection: String, documentId: String): Map<String, Any>? {
        return try {
            val result: DocumentSnapshot = db.collection(collection)
                .document(documentId)
                .get()
                .await()
            result.data
        } catch (e: Exception) {
            Logger.log("讀取文件失敗 [集合: $collection, ID: $documentId]: ${e.message}", tag = "FirestoreRepository")
            null
        }
    }

    // 更新文件（完全替換，不是部分更新）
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
            Logger.log("更新文件失敗 [集合: $collection, ID: $documentId]: ${e.message}", tag = "FirestoreRepository")
            false
        }
    }

    // 刪除文件
    suspend fun deleteDocument(collection: String, documentId: String): Boolean {
        return try {
            db.collection(collection)
                .document(documentId)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            Logger.log("刪除文件失敗 [集合: $collection, ID: $documentId]: ${e.message}", tag = "FirestoreRepository")
            false
        }
    }

    // 取得伺服器時間戳記（避免時區問題）
    fun serverTimestamp(): FieldValue {
        return FieldValue.serverTimestamp()
    }
}
