# Google Sign-In 實作教學

## 📋 目錄
1. [整體架構](#整體架構)
2. [數據流程](#數據流程)
3. [文件說明](#文件說明)
4. [原理詳解](#原理詳解)
5. [配置步驟](#配置步驟)
6. [測試驗證](#測試驗證)

---

## 整體架構

### MVVM 架構圖

```
┌─────────────────────────────────────────────────────────────┐
│                        UI 層 (View)                          │
│                    LoginScreen.kt                            │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ • Google 登入按鈕                                      │   │
│  │ • 點擊時調用 onGoogleSignInClick()                    │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                    連接層 (Route)                            │
│                    LoginRoute.kt                             │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ • 初始化 Google Sign-In SDK                          │   │
│  │ • 管理 GoogleSignInClient                            │   │
│  │ • 處理 Activity 結果                                  │   │
│  │ • 調用 ViewModel 進行業務邏輯                         │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                   ViewModel 層                               │
│                    LoginViewModel.kt                         │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ • onGoogleSignInClick(idToken, onSuccess, onError)  │   │
│  │ • 調用 GoogleAuthRepository 進行 Firebase 認證       │   │
│  │ • 更新 UiState 狀態                                  │   │
│  │ • 設置 UserSession 全局會話                          │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                   Repository 層                              │
│                    GoogleAuthRepository.kt                   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ • signInWithGoogle(idToken)                          │   │
│  │ • 使用 ID Token 創建 Firebase Credential             │   │
│  │ • 登入 Firebase Authentication                       │   │
│  │ • 創建或更新用戶到 Firestore                         │   │
│  │ • 返回 GoogleSignInResult                            │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                    數據層 (Model)                            │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ • GoogleSignInResult (Success/Error/Loading)         │   │
│  │ • User (用戶數據模型)                                │   │
│  │ • UserSession (全局會話管理)                         │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                  外部服務                                    │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ • Firebase Authentication                            │   │
│  │ • Firestore Database                                 │   │
│  │ • Google Sign-In SDK                                 │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## 數據流程

### 完整的 Google Sign-In 流程

```
1. 用戶點擊 Google 登入按鈕
   ↓
2. LoginScreen.onGoogleSignInClick() 被調用
   ↓
3. LoginRoute 啟動 Google Sign-In Intent
   ├─ 初始化 GoogleSignInOptions
   ├─ 設置 Web Client ID
   ├─ 設置 requestEmail()
   └─ 啟動 GoogleSignInClient.signInIntent
   ↓
4. 用戶選擇 Google 帳號並授權
   ↓
5. Google 返回 SignInAccount 結果
   ├─ account.idToken (Google ID Token)
   ├─ account.email (用戶郵箱)
   └─ account.displayName (用戶顯示名稱)
   ↓
6. LoginRoute 處理結果
   ├─ 提取 idToken
   └─ 調用 LoginViewModel.onGoogleSignInClick(idToken, onSuccess, onError)
   ↓
7. LoginViewModel 調用 GoogleAuthRepository.signInWithGoogle(idToken)
   ↓
8. GoogleAuthRepository 執行以下操作：
   ├─ 使用 idToken 創建 Firebase Credential
   │  └─ GoogleAuthProvider.getCredential(idToken, null)
   ├─ 使用 Credential 登入 Firebase
   │  └─ firebaseAuth.signInWithCredential(credential)
   ├─ 獲取 Firebase User 信息
   │  └─ authResult.user
   ├─ 創建或更新用戶到 Firestore
   │  └─ userRepository.createOrUpdateUser(user)
   └─ 返回 GoogleSignInResult.Success
   ↓
9. LoginViewModel 接收結果
   ├─ 更新 UiState
   ├─ 設置 UserSession (當前登入用戶)
   └─ 調用 onSuccess 回調
   ↓
10. LoginRoute 接收 onSuccess 回調
    ├─ 顯示成功 Toast
    └─ 調用 onLogin() 導航到首頁
    ↓
11. 首頁顯示當前用戶的交易記錄
```

### 數據結構轉換

```
Google Sign-In Result
{
  idToken: "eyJhbGciOiJSUzI1NiIsImtpZCI6IjEyMyJ9...",
  email: "user@gmail.com",
  displayName: "John Doe"
}
    ↓
Firebase Credential
{
  provider: "google.com",
  token: idToken
}
    ↓
Firebase User
{
  uid: "firebase_user_id_123",
  email: "user@gmail.com",
  displayName: "John Doe"
}
    ↓
Firestore User Document
{
  id: "firebase_user_id_123",
  account: "user@gmail.com",
  password: "" (Google Sign-In 不使用密碼)
}
    ↓
UserSession (全局會話)
{
  currentUserId: "firebase_user_id_123",
  currentUserEmail: "user@gmail.com"
}
```

---

## 文件說明

### 1. LoginScreen.kt
**職責**：UI 層，顯示登入界面

```kotlin
// Google 登入按鈕
OutlinedButton(
    onClick = {
        focusManager.clearFocus()
        onGoogleSignInClick()  // 調用回調
    },
    modifier = Modifier
        .weight(1f)
        .height(48.dp),
    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
        containerColor = Color.White,
        contentColor = Color(0xFF6F6B61)
    )
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.google_icon),
            contentDescription = "Google Icon",
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Google",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
```

**關鍵點**：
- 只負責 UI 展示
- 調用 `onGoogleSignInClick()` 回調
- 不涉及業務邏輯

---

### 2. LoginRoute.kt
**職責**：連接層，管理 Google Sign-In SDK 和 ViewModel

```kotlin
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onCalculator: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val context: Context = LocalContext.current
    
    // ========================================================================
    // Google Sign-In SDK 初始化和調用
    // ========================================================================
    // 1. 初始化 GoogleSignInClient
    val googleSignInClient: GoogleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("YOUR_WEB_CLIENT_ID")  // 設置 Web Client ID
            .requestEmail()                         // 請求郵箱權限
            .build()
        GoogleSignIn.getClient(context, gso)
    }
    
    // 2. 創建 Activity 結果啟動器
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            // 3. 處理 Google Sign-In 結果
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)
            
            if (account != null && account.idToken != null) {
                // 4. 提取 ID Token 並調用 ViewModel
                viewModel.onGoogleSignInClick(
                    idToken = account.idToken!!,
                    onSuccess = { displayName ->
                        Toast.makeText(context, "Google 登入成功！歡迎 $displayName", Toast.LENGTH_SHORT).show()
                        onLogin()  // 導航到首頁
                    },
                    onError = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        } catch (e: ApiException) {
            Toast.makeText(context, "Google 登入失敗：${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    // 5. 傳遞回調到 UI
    LoginScreen(
        // ... 其他參數 ...
        onGoogleSignInClick = {
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }
    )
}
```

**關鍵點**：
- 初始化 Google Sign-In SDK
- 管理 Activity 結果
- 提取 ID Token
- 調用 ViewModel 進行業務邏輯
- 處理成功/失敗回調

---

### 3. LoginViewModel.kt
**職責**：ViewModel 層，業務邏輯

```kotlin
class LoginViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val googleAuthRepository: GoogleAuthRepository = GoogleAuthRepository()
) : ViewModel() {
    
    fun onGoogleSignInClick(
        idToken: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // 1. 調用 Repository 進行 Firebase 認證
                val result = googleAuthRepository.signInWithGoogle(idToken)
                
                when (result) {
                    is GoogleSignInResult.Success -> {
                        // 2. 更新 UiState
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = null
                        )
                        
                        // 3. 設置 UserSession
                        UserSession.setCurrentUser(
                            userId = result.userId,
                            email = result.email,
                            displayName = result.displayName
                        )
                        
                        // 4. 調用成功回調
                        onSuccess(result.displayName)
                    }
                    is GoogleSignInResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                        onError(result.message)
                    }
                    is GoogleSignInResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "登入失敗：${e.message}"
                )
                onError("登入失敗：${e.message}")
            }
        }
    }
}
```

**關鍵點**：
- 調用 GoogleAuthRepository
- 更新 UiState
- 設置 UserSession
- 處理成功/失敗回調

---

### 4. GoogleAuthRepository.kt
**職責**：Repository 層，Firebase 認證邏輯

```kotlin
class GoogleAuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val userRepository: UserRepository = UserRepository()
) {
    
    suspend fun signInWithGoogle(idToken: String): GoogleSignInResult {
        return try {
            // 1. 使用 Google ID Token 創建 Firebase Credential
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            
            // 2. 使用 Credential 登入 Firebase
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user
            
            if (firebaseUser != null) {
                // 3. 創建或更新用戶到 Firestore
                val user = User(
                    id = firebaseUser.uid,
                    account = firebaseUser.email ?: firebaseUser.displayName ?: "Google User",
                    password = ""  // Google Sign-In 不使用密碼
                )
                
                userRepository.createOrUpdateUser(user)
                
                // 4. 返回成功結果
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
}
```

**關鍵點**：
- 使用 ID Token 創建 Firebase Credential
- 登入 Firebase Authentication
- 創建或更新用戶到 Firestore
- 返回統一的結果格式

---

### 5. GoogleSignInResult.kt
**職責**：Model 層，結果封裝

```kotlin
sealed class GoogleSignInResult {
    // 登入成功
    data class Success(
        val userId: String,      // Firebase 用戶 ID
        val email: String,       // 用戶郵箱
        val displayName: String  // 用戶顯示名稱
    ) : GoogleSignInResult()
    
    // 登入失敗
    data class Error(val message: String) : GoogleSignInResult()
    
    // 加載中
    object Loading : GoogleSignInResult()
}
```

**關鍵點**：
- 使用 Sealed Class 統一管理結果
- 支持三種狀態：Success、Error、Loading
- 便於在 ViewModel 中進行 when 表達式判斷

---

## 原理詳解

### 1. Google ID Token 的作用

**什麼是 ID Token？**
- Google 簽發的 JWT (JSON Web Token)
- 包含用戶身份信息（uid、email、displayName 等）
- 由 Google 私鑰簽名，無法偽造

**為什麼需要 ID Token？**
- Firebase 需要驗證用戶身份
- ID Token 是 Google 和 Firebase 之間的信任橋樑
- Firebase 可以驗證 Token 的真實性

**流程**：
```
Google Sign-In SDK
    ↓
用戶授權
    ↓
Google 返回 ID Token
    ↓
LoginRoute 提取 ID Token
    ↓
GoogleAuthProvider.getCredential(idToken, null)
    ↓
Firebase Credential
    ↓
firebaseAuth.signInWithCredential(credential)
    ↓
Firebase 驗證 Token
    ↓
Firebase User 創建/登入
```

---

### 2. Firebase Credential 的作用

**什麼是 Credential？**
- Firebase 認證的中間格式
- 包含認證提供者信息（provider = "google.com"）
- 包含認證令牌（ID Token）

**為什麼需要 Credential？**
- Firebase 支持多種認證方式（Google、Facebook、Email 等）
- Credential 統一了不同認證方式的接口
- Firebase 可以根據 Credential 類型進行相應處理

**創建方式**：
```kotlin
// Google 認證
val googleCredential = GoogleAuthProvider.getCredential(idToken, null)

// Email 認證
val emailCredential = EmailAuthProvider.getCredential(email, password)

// Facebook 認證
val facebookCredential = FacebookAuthProvider.getCredential(accessToken)
```

---

### 3. Firebase User 和 Firestore User 的區別

| 特性 | Firebase User | Firestore User |
|------|---------------|----------------|
| 存儲位置 | Firebase Authentication | Firestore Database |
| 用途 | 身份認證 | 業務數據存儲 |
| 字段 | uid, email, displayName 等 | id, account, password, 創建時間等 |
| 創建時機 | signInWithCredential 時自動創建 | 手動調用 createOrUpdateUser 創建 |
| 修改方式 | 通過 Firebase Auth API | 通過 Firestore API |

**為什麼需要兩者？**
- Firebase User：用於身份驗證和會話管理
- Firestore User：用於存儲額外的業務數據（如交易記錄關聯）

**同步流程**：
```
Google Sign-In
    ↓
Firebase User 創建
    ↓
GoogleAuthRepository 提取 Firebase User 信息
    ↓
創建 User 對象
    ↓
userRepository.createOrUpdateUser(user)
    ↓
Firestore User 文檔創建/更新
```

---

### 4. UserSession 的作用

**什麼是 UserSession？**
- 全局會話管理對象
- 存儲當前登入用戶信息
- 在應用生命周期內保持

**為什麼需要 UserSession？**
- 多個頁面需要知道當前登入用戶
- 避免重複查詢 Firebase
- 提供統一的用戶信息訪問接口

**使用場景**：
```kotlin
// 在 HomeViewModel 中
val currentUserId = UserSession.getCurrentUserId()
val transactions = transactionRepository.getTransactionsByUserId(currentUserId)

// 在 TransactionViewModel 中
val currentUserId = UserSession.getCurrentUserId()
transaction.userId = currentUserId
transactionRepository.addTransaction(transaction)

// 在 HomeRoute 中
val currentUserId = UserSession.getCurrentUserId()
HomeScreen(userId = currentUserId)
```

---

### 5. 異步操作和 Coroutine

**為什麼使用 Coroutine？**
- Firebase 操作是異步的（網絡請求）
- 不能在主線程執行
- Coroutine 提供簡潔的異步編程方式

**流程**：
```kotlin
viewModelScope.launch {  // 啟動 Coroutine
    try {
        // 異步調用 Repository
        val result = googleAuthRepository.signInWithGoogle(idToken)
        
        // 等待結果返回
        when (result) {
            is GoogleSignInResult.Success -> {
                // 更新 UI 狀態
                _uiState.value = _uiState.value.copy(...)
            }
            // ...
        }
    } catch (e: Exception) {
        // 處理異常
    }
}
```

**關鍵點**：
- `viewModelScope.launch` 在 ViewModel 作用域內啟動 Coroutine
- `suspend fun` 標記異步函數
- `.await()` 等待 Task 完成並返回結果

---

## 配置步驟

### 1. Firebase Console 配置

**步驟**：
1. 進入 https://console.firebase.google.com/
2. 選擇專案 `my-ledger-733d5`
3. 進入專案設定 (⚙️)
4. 找到 Android 應用 `com.example.my_money`
5. 添加 SHA-1 指紋：
   ```
   D3:98:F9:9F:90:68:16:2A:EA:8D:14:0C:1A:B6:39:D3:F3:C9:33:66
   ```
6. 點擊「儲存」
7. 下載更新的 `google-services.json`
8. 替換 `app/google-services.json`

---

### 2. build.gradle.kts 配置

**添加依賴**：
```gradle
dependencies {
    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:21.0.0")
    
    // Firebase Auth
    implementation("com.google.firebase:firebase-auth-ktx")
}
```

---

### 3. LoginRoute.kt 配置

**替換 Web Client ID**：
```kotlin
val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
    .requestIdToken("406059923871-t2vq6hq5h6ekjmlnfkhlg1cp1iqn1v71.apps.googleusercontent.com")
    .requestEmail()
    .build()
```

Web Client ID 可以在 `google-services.json` 中找到：
```json
{
  "oauth_client": [
    {
      "client_id": "406059923871-t2vq6hq5h6ekjmlnfkhlg1cp1iqn1v71.apps.googleusercontent.com",
      "client_type": 3
    }
  ]
}
```

---

### 4. AndroidManifest.xml 配置

**添加網絡權限**：
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

---

## 測試驗證

### 1. 編譯測試

```bash
./gradlew clean build
```

**預期結果**：
```
BUILD SUCCESSFUL in 7m 15s
```

---

### 2. 功能測試

**測試步驟**：

1. **啟動應用**
   - 在 Android Studio 中點擊 Run
   - 或按 Shift + F10

2. **進入登入頁面**
   - 應用啟動後自動進入登入頁面

3. **點擊 Google 登入按鈕**
   - 應該彈出 Google 帳號選擇界面

4. **選擇 Google 帳號**
   - 選擇你的 Google 帳號
   - 點擊「繼續」

5. **授權應用**
   - 同意應用訪問你的 Google 帳號信息
   - 點擊「允許」

6. **驗證登入成功**
   - 應該看到 Toast 提示：「Google 登入成功！歡迎 [用戶名]」
   - 應該自動導航到首頁
   - 首頁應該顯示當前用戶的交易記錄

---

### 3. 常見問題排查

**問題 1：錯誤 10 (DEVELOPER_ERROR)**
- 原因：Web Client ID 配置不正確
- 解決：
  1. 確認 Web Client ID 正確
  2. 確認 SHA-1 指紋已添加到 Firebase Console
  3. 重新下載 `google-services.json`

**問題 2：無法連接到 Google**
- 原因：網絡問題或 Firebase 配置不完整
- 解決：
  1. 檢查網絡連接
  2. 確認 Firebase 已啟用 Google Sign-In
  3. 檢查 `google-services.json` 是否正確

**問題 3：登入成功但首頁無交易記錄**
- 原因：UserSession 未正確設置或首頁未使用 userId 過濾
- 解決：
  1. 檢查 UserSession.setCurrentUser() 是否被調用
  2. 檢查 HomeViewModel 是否使用 UserSession.getCurrentUserId()
  3. 檢查 TransactionRepository 是否支持 userId 過濾

---

## 總結

### 核心概念

| 概念 | 說明 |
|------|------|
| **Google ID Token** | Google 簽發的身份令牌，用於 Firebase 認證 |
| **Firebase Credential** | Firebase 認證的中間格式，統一不同認證方式 |
| **Firebase User** | 由 Firebase Authentication 管理的用戶身份 |
| **Firestore User** | 存儲在 Firestore 中的業務用戶數據 |
| **UserSession** | 全局會話管理，存儲當前登入用戶信息 |
| **Sealed Class** | Kotlin 密封類，用於統一管理結果類型 |
| **Coroutine** | Kotlin 異步編程框架，用於非阻塞操作 |

### 最佳實踐

1. **分層設計**
   - UI 層只負責展示
   - Route 層負責 SDK 調用和結果處理
   - ViewModel 層負責業務邏輯
   - Repository 層負責數據操作

2. **錯誤處理**
   - 使用 Sealed Class 統一管理結果
   - 使用 try-catch 捕獲異常
   - 提供有意義的錯誤信息

3. **狀態管理**
   - 使用 UiState 管理 UI 狀態
   - 使用 UserSession 管理全局會話
   - 避免直接修改 UI 狀態

4. **異步操作**
   - 使用 viewModelScope.launch 啟動 Coroutine
   - 使用 suspend 函數標記異步操作
   - 使用 .await() 等待 Task 完成

---

## 相關文件

- `LoginScreen.kt` - UI 層
- `LoginRoute.kt` - 連接層
- `LoginViewModel.kt` - ViewModel 層
- `GoogleAuthRepository.kt` - Repository 層
- `GoogleSignInResult.kt` - Model 層
- `UserRepository.kt` - 用戶數據操作
- `UserSession.kt` - 全局會話管理
- `google-services.json` - Firebase 配置文件
- `build.gradle.kts` - 依賴配置

---

**最後更新**：2025-11-24
**作者**：Cascade AI Assistant
