package com.example.my_money.data.repositories

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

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

    fun serverTimestamp(): FieldValue {
        return FieldValue.serverTimestamp()
    }
}
