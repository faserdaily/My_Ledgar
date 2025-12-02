# Google Sign-In 實作教學

## 📋 目錄
1. [功能概述](#功能概述)
2. [整體架構](#整體架構)
3. [實作步驟](#實作步驟)
4. [測試驗證](#測試驗證)

---

## 功能概述

### Google Sign-In 功能
- **Google 登入按鈕**：在登入頁面提供 Google 登入選項
- **ID Token 獲取**：從 Google 獲取 ID Token
- **Firebase 認證**：使用 ID Token 進行 Firebase 認證
- **使用者建立**：自動建立或更新 Firestore 中的使用者
- **會話管理**：登入成功後設置全局使用者會話

---

## 整體架構

### MVVM 架構圖

```
【UI 層】LoginScreen.kt
    ↓
【連接層】LoginRoute.kt（初始化 Google Sign-In SDK）
    ↓
【ViewModel 層】LoginViewModel.kt（業務邏輯）
    ↓
【Repository 層】GoogleAuthRepository.kt（Firebase 認證）
    ↓
【外部服務】Firebase Authentication + Firestore
```

### 數據流程

```
用戶點擊 Google 登入按鈕
    ↓
LoginRoute 啟動 Google Sign-In Intent
    ↓
用戶選擇 Google 帳號並授權
    ↓
Google 返回 ID Token
    ↓
LoginViewModel 調用 GoogleAuthRepository.signInWithGoogle(idToken)
    ↓
GoogleAuthRepository 使用 ID Token 進行 Firebase 認證
    ↓
建立或更新 Firestore 中的使用者
    ↓
返回 GoogleSignInResult.Success
    ↓
設置 UserSession 全局會話
    ↓
導航到首頁
```

---

## 實作步驟

### 1. Firebase Console 配置

1. 進入 https://console.firebase.google.com/
2. 選擇專案
3. 進入專案設定 (⚙️)
4. 找到 Android 應用 `com.example.my_money`
5. 添加 SHA-1 指紋
6. 下載更新的 `google-services.json`
7. 替換 `app/google-services.json`

### 2. build.gradle.kts 配置

```gradle
dependencies {
    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:21.0.0")
    
    // Firebase Auth
    implementation("com.google.firebase:firebase-auth-ktx")
}
```

### 3. 核心文件

| 文件 | 職責 |
|------|------|
| **LoginRoute.kt** | 初始化 GoogleSignInClient，處理 Google Sign-In 結果 |
| **LoginViewModel.kt** | 調用 GoogleAuthRepository 進行認證，設置 UserSession |
| **GoogleAuthRepository.kt** | 使用 ID Token 進行 Firebase 認證，建立 Firestore 使用者 |
| **GoogleSignInResult.kt** | 封裝認證結果（Success、Error、Loading） |

---

## 測試驗證

### 功能測試

1. **啟動應用** - 進入登入頁面
2. **點擊 Google 登入按鈕** - 彈出 Google 帳號選擇界面
3. **選擇 Google 帳號** - 選擇帳號並授權
4. **驗證登入成功** - 看到 Snackbar 提示「Google 登入成功！」
5. **驗證導航** - 自動導航到首頁
6. **驗證會話** - 首頁顯示當前使用者的交易記錄

### 常見問題

| 問題 | 原因 | 解決方案 |
|------|------|---------|
| 錯誤 10 (DEVELOPER_ERROR) | Web Client ID 配置不正確 | 確認 Web Client ID 和 SHA-1 指紋 |
| 無法連接到 Google | 網絡問題或 Firebase 配置不完整 | 檢查網絡和 Firebase 設定 |
| 登入成功但首頁無交易 | UserSession 未設置 | 檢查 UserSession.setCurrentUser() 是否被調用 |

---

**最後更新**：2025-11-27
