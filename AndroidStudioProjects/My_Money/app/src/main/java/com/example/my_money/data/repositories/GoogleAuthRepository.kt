package com.example.my_money.data.repositories

import com.example.my_money.data.models.GoogleSignInResult
import com.example.my_money.data.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class GoogleAuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val userRepository: UserRepository = UserRepository()
) {

    suspend fun signInWithGoogle(idToken: String): GoogleSignInResult {
        return try {

            val credential = GoogleAuthProvider.getCredential(idToken, null)

            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user

            if (firebaseUser != null) {

                val user = User(
                    id = firebaseUser.uid,
                    account = firebaseUser.email ?: firebaseUser.displayName ?: "Google User",
                    password = ""
                )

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

    suspend fun signOut() {
        try {
            firebaseAuth.signOut()
        } catch (e: Exception) {
            android.util.Log.e("GoogleAuthRepository", "登出失敗", e)
        }
    }
}
