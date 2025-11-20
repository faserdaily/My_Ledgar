package com.example.my_money.data

// ============================================================================
// UserSession
// ============================================================================
// 全局用戶會話管理，存儲當前登入用戶的信息
// 設計原理：
// 1. 單例模式，應用全局只有一個實例
// 2. 存儲當前登入用戶的 ID 和帳號
// 3. 在登入時設置，在登出時清除
// ============================================================================
object UserSession {
    // 當前登入用戶的 ID
    var currentUserId: String = ""
    
    // 當前登入用戶的帳號
    var currentUserAccount: String = ""
    
    // 設置當前用戶
    fun setCurrentUser(userId: String, account: String) {
        currentUserId = userId
        currentUserAccount = account
    }
    
    // 清除當前用戶
    fun clearCurrentUser() {
        currentUserId = ""
        currentUserAccount = ""
    }
    
    // 檢查是否有用戶登入
    fun isUserLoggedIn(): Boolean {
        return currentUserId.isNotEmpty()
    }
}
