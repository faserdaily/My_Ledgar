package com.example.my_money.data.repositories

import com.example.my_money.data.models.GoogleSignInResult
import com.example.my_money.data.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

// ============================================================================
// GoogleAuthRepository
// ============================================================================
// 負責 Firebase Authentication 的 Google Sign-In 邏輯
// 用途：
// 1. 使用 Google ID Token 登入 Firebase
// 2. 創建或更新用戶信息到 Firestore
// 3. 處理登出邏輯
// ============================================================================
class GoogleAuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val userRepository: UserRepository = UserRepository()
) {

    // ========================================================================
    // 使用 Google ID Token 登入 Firebase
    // ========================================================================
    // 參數：idToken - Google Sign-In 返回的 ID Token
    // 返回：GoogleSignInResult - 登入結果（成功/失敗/加載中）
    // 原理：
    // 1. 使用 ID Token 創建 Firebase Credential
    // 2. 使用 Credential 登入 Firebase
    // 3. 獲取用戶信息並保存到 Firestore
    // ========================================================================
    suspend fun signInWithGoogle(idToken: String): GoogleSignInResult {
        return try {
            // 使用 Google ID Token 創建 Firebase Credential
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            
            // 使用 Credential 登入 Firebase
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user
            
            if (firebaseUser != null) {
                // 創建或更新用戶到 Firestore
                val user = User(
                    id = firebaseUser.uid,
                    account = firebaseUser.email ?: firebaseUser.displayName ?: "Google User",
                    password = ""  // Google Sign-In 不使用密碼
                )
                
                // 保存用戶到 Firestore
                userRepository.createOrUpdateUser(user)
                
                GoogleSignInResult.Success(
                    userId = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    displayName = firebaseUser.displayName ?: "User"
                )
            } else {
                GoogleSignInResult.Error("無法獲取用戶信息")
            }
        } catch (e: Exception) {
            GoogleSignInResult.Error("Google 登入失敗：${e.message}")
        }
    }

    // ========================================================================
    // 登出
    // ========================================================================
    // 原理：登出 Firebase Auth
    // ========================================================================
    suspend fun signOut() {
        try {
            firebaseAuth.signOut()
        } catch (e: Exception) {
            android.util.Log.e("GoogleAuthRepository", "登出失敗", e)
        }
    }
}
