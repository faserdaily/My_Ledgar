# ViewModel 運作原理詳細教學 - 第一部分

## 目錄
1. [核心概念](#核心概念)
2. [Login 模塊的完整流程](#login-模塊的完整流程)
3. [四個文件的職責](#四個文件的職責)
4. [交互過程詳解](#交互過程詳解)

---

## 核心概念

### 什麼是 ViewModel？

**簡單說：ViewModel 是一個「中間人」**

```
用戶操作 (UI層)
    ↓
ViewModel (中間人)
    ↓
數據層 (Repository)
    ↓
數據庫 (Firestore)
```

ViewModel 的作用：
- **接收** UI 層的用戶操作（點擊、輸入等）
- **處理** 業務邏輯（驗證、計算等）
- **調用** Repository 進行數據操作
- **更新** UI 狀態，讓 UI 自動重新繪製

### 為什麼需要 ViewModel？

**問題：** 如果 UI 層直接調用 Repository，會有什麼問題？

```kotlin
// ❌ 不好的做法：UI 層直接調用 Repository
@Composable
fun LoginScreen() {
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    
    Button(onClick = {
        isLoading = true
        // 直接調用 Repository
        val user = UserRepository().loginUser(account, password)
        if (user != null) {
            isLoading = false
            // 導航到首頁
        } else {
            error = "帳號或密碼錯誤"
            isLoading = false
        }
    }) {
        Text("登入")
    }
}
```

**問題：**
1. **狀態分散** - 每個 UI 都要管理自己的狀態（account、password、isLoading、error）
2. **代碼重複** - 多個頁面都需要登入，代碼會重複
3. **難以測試** - UI 層混合了業務邏輯，難以單獨測試
4. **屏幕旋轉問題** - 手機旋轉時，狀態會丟失
5. **性能問題** - Repository 在 UI 層創建，會隨著 Compose 重組而重複創建

**解決方案：使用 ViewModel**

```kotlin
// ✅ 好的做法：使用 ViewModel
@Composable
fun LoginRoute(
    onLogin: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()  // ViewModel 由系統管理，屏幕旋轉時不會重新創建
) {
    val uiState = loginViewModel.uiState  // 從 ViewModel 獲取狀態
    
    LoginScreen(
        uiState = uiState,
        onAccountChanged = { loginViewModel.onAccountChanged(it) },  // 用戶輸入時調用 ViewModel
        onLoginClick = { loginViewModel.onLoginClick { onLogin() } }  // 點擊登入時調用 ViewModel
    )
}
```

---

## Login 模塊的完整流程

### 文件結構

```
ui/login/
├── LoginUiState.kt      ← 定義 UI 狀態（數據容器）
├── LoginViewModel.kt    ← 管理狀態和業務邏輯（中間人）
├── LoginRoute.kt        ← 連接 Navigation 和 Screen（橋接層）
└── LoginScreen.kt       ← 純 UI 組件（展示層）
```

### 數據流向

```
用戶操作
    ↓
LoginScreen (純 UI)
    ↓
LoginRoute (橋接層)
    ↓
LoginViewModel (業務邏輯)
    ↓
UserRepository (數據操作)
    ↓
Firestore (數據庫)
```

---

## 四個文件的職責

### 1️⃣ LoginUiState.kt - 狀態容器

**職責：** 定義 UI 需要的所有數據

```kotlin
data class LoginUiState(
    val account: String = "",                           // 帳號輸入框的值
    val password: String = "",                          // 密碼輸入框的值
    val loginError: String? = null,                     // 登入錯誤訊息
    val isLoggingIn: Boolean = false,                   // 是否正在登入（用於顯示加載動畫）
    val showForgotPasswordDialog: Boolean = false,      // 是否顯示重設密碼對話框
    val forgotPasswordAccount: String = "",             // 重設密碼對話框中的帳號
    val forgotPasswordError: String? = null,            // 重設密碼錯誤訊息
    val forgotPasswordSuccessMessage: String? = null,   // 重設密碼成功訊息
    val isResettingPassword: Boolean = false,           // 是否正在重設密碼
    val showDeleteAllUsersDialog: Boolean = false,      // 是否顯示刪除確認對話框
    val isDeletingAllUsers: Boolean = false             // 是否正在刪除所有使用者
)
```

**關鍵點：**
- 使用 `data class`（不可變數據類）
- 所有屬性都有默認值
- 只包含 UI 需要的數據，不包含業務邏輯

**為什麼使用 data class？**
- 自動生成 `copy()` 方法，方便創建新狀態
- 自動生成 `equals()` 和 `hashCode()`，方便比較
- Compose 可以自動檢測狀態變化

---

### 2️⃣ LoginViewModel.kt - 業務邏輯中心

**職責：** 
- 管理 UI 狀態
- 處理業務邏輯
- 調用 Repository 進行數據操作
- 根據結果更新 UI 狀態

```kotlin
class LoginViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val googleAuthRepository: GoogleAuthRepository = GoogleAuthRepository()
) : ViewModel() {
    
    // 1. 定義狀態變量（Compose 會監聽這個變量的變化）
    // 所謂的變化，指的是 uiState 的位址
    // 當 copy() 一個新的出來後，再往回賦值，則變成新物件
    var uiState by mutableStateOf(LoginUiState())
        private set  // 只允許 ViewModel 內部修改
    
    // 2. 定義事件處理方法
    fun onAccountChanged(newValue: String) {
        // 更新狀態：創建新的 LoginUiState，只改變 account 字段
        uiState = uiState.copy(
            account = newValue,
            loginError = null  // 清除錯誤訊息
        )
    }
    
    // 3. 定義業務邏輯方法
    fun onLoginClick(onLoginSuccess: (String) -> Unit) {
        // 驗證輸入
        if (uiState.account.isBlank()) {
            uiState = uiState.copy(loginError = "請輸入帳號")
            return
        }
        
        // 在協程中進行異步操作
        viewModelScope.launch {
            // 更新狀態：開始登入
            uiState = uiState.copy(isLoggingIn = true, loginError = null)
            
            try {
                // 調用 Repository 進行數據操作
                val user = userRepository.loginUser(uiState.account, uiState.password)
                
                if (user != null) {
                    // 設置當前用戶會話
                    UserSession.setCurrentUser(user.id ?: "", user.account)
                    
                    // 更新狀態：登入成功
                    uiState = uiState.copy(isLoggingIn = false)
                    
                    // 調用回調函數，通知上層（LoginRoute）
                    onLoginSuccess(user.account)
                } else {
                    // 更新狀態：登入失敗
                    uiState = uiState.copy(
                        isLoggingIn = false,
                        loginError = "帳號或密碼錯誤"
                    )
                }
            } catch (e: Exception) {
                // 更新狀態：發生錯誤
                uiState = uiState.copy(
                    isLoggingIn = false,
                    loginError = "登入時發生錯誤，請稍後再試"
                )
            }
        }
    }
}
```

**關鍵點：**
- 繼承 `ViewModel`（系統會自動管理生命週期）
- 使用 `mutableStateOf()` 定義狀態（Compose 會監聽變化）
- 使用 `private set` 防止外部直接修改狀態
- 使用 `viewModelScope.launch` 進行異步操作
- 使用 `copy()` 創建新狀態（不可變性）

**為什麼使用 `copy()`？**

```kotlin
// ❌ 不好的做法：直接修改狀態
uiState.account = "new account"  // Compose 可能檢測不到變化

// ✅ 好的做法：創建新狀態
uiState = uiState.copy(account = "new account")  // Compose 能檢測到變化
```

---

### 3️⃣ LoginRoute.kt - 橋接層

**職責：**
- 連接 Navigation 層和 UI 層
- 創建 ViewModel 實例
- 處理 Android 特定 API（Toast、Context 等）
- 連接 ViewModel 狀態與 Screen 組件

```kotlin
@Composable
fun LoginRoute(
    onLogin: () -> Unit,           // 登入成功後的導航回調
    onRegister: () -> Unit,        // 點擊註冊按鈕的導航回調
    onCalculator: () -> Unit,      // 點擊計算器按鈕的導航回調
    loginViewModel: LoginViewModel = viewModel()  // 由系統創建和管理的 ViewModel
) {
    // 1. 從 ViewModel 獲取 UI 狀態
    val uiState = loginViewModel.uiState
    
    // 2. 獲取 Android Context（用於顯示 Toast）
    val context = LocalContext.current
    
    // 3. 初始化 Google Sign-In（Android 特定 API）
    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("...")
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }
    
    // 4. 調用 LoginScreen，傳入狀態和回調
    LoginScreen(
        uiState = uiState,
        onAccountChanged = { newValue ->
            loginViewModel.onAccountChanged(newValue)  // 用戶輸入時調用 ViewModel
        },
        onLoginClick = {
            loginViewModel.onLoginClick { account ->
                Toast.makeText(context, "登入成功！歡迎 $account", Toast.LENGTH_SHORT).show()
                onLogin()  // 導航到首頁
            }
        },
        onRegisterClick = onRegister,
        // ... 其他回調
    )
}
```

**關鍵點：**
- 使用 `@Composable` 註解
- 參數中有 `viewModel: LoginViewModel = viewModel()`
  - `viewModel()` 是 Compose 提供的函數，會自動創建和管理 ViewModel
  - 系統會確保同一個 Navigation 路由中，ViewModel 只創建一次
  - 屏幕旋轉時，ViewModel 不會重新創建（狀態保留）
- 處理 Android 特定 API（Toast、Context 等）
- 連接 ViewModel 方法和 Screen 回調

---

### 4️⃣ LoginScreen.kt - 純 UI 層

**職責：**
- 只負責 UI 布局和展示
- 不包含業務邏輯
- 通過回調將用戶操作傳遞給上層

```kotlin
@Composable
fun LoginScreen(
    uiState: LoginUiState,                          // 接收狀態
    onAccountChanged: (String) -> Unit,             // 帳號變化回調
    onPasswordChanged: (String) -> Unit,            // 密碼變化回調
    onLoginClick: () -> Unit,                       // 登入按鈕回調
    onRegisterClick: () -> Unit,                    // 註冊按鈕回調
    // ... 其他回調
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // 背景圖
        Image(
            painter = painterResource(id = R.drawable.zen_art),
            contentDescription = "背景圖",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        
        // 登入表單
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(16.dp)
        ) {
            // 帳號輸入框
            OutlinedTextField(
                value = uiState.account,  // 顯示狀態中的帳號
                onValueChange = onAccountChanged,  // 用戶輸入時調用回調
                label = { Text("帳號") }
            )
            
            // 密碼輸入框
            OutlinedTextField(
                value = uiState.password,  // 顯示狀態中的密碼
                onValueChange = onPasswordChanged,  // 用戶輸入時調用回調
                label = { Text("密碼") },
                visualTransformation = PasswordVisualTransformation()
            )
            
            // 錯誤訊息
            if (uiState.loginError != null) {
                Text(
                    text = uiState.loginError,
                    color = Color.Red
                )
            }
            
            // 登入按鈕
            Button(
                onClick = onLoginClick,  // 點擊時調用回調
                enabled = !uiState.isLoggingIn  // 正在登入時禁用按鈕
            ) {
                if (uiState.isLoggingIn) {
                    CircularProgressIndicator()  // 顯示加載動畫
                } else {
                    Text("登入")
                }
            }
            
            // 註冊按鈕
            TextButton(onClick = onRegisterClick) {
                Text("沒有帳號？點擊註冊")
            }
        }
    }
}
```

**關鍵點：**
- 使用 `@Composable` 註解
- 所有參數都是回調或狀態，沒有業務邏輯
- 根據 `uiState` 顯示 UI
- 用戶操作時調用回調函數

---

## 交互過程詳解

### 場景 1：用戶輸入帳號

```
用戶在帳號輸入框輸入 "john"
    ↓
LoginScreen 的 OutlinedTextField 觸發 onValueChange 回調
    ↓
LoginRoute 中的 onAccountChanged 被調用
    ↓
viewModel.onAccountChanged("john") 被調用
    ↓
ViewModel 更新狀態：
    uiState = uiState.copy(account = "john", loginError = null)
    ↓
Compose 檢測到 uiState 變化
    ↓
LoginScreen 重新繪製
    ↓
OutlinedTextField 顯示新的帳號值 "john"
```

### 場景 2：用戶點擊登入按鈕

```
用戶點擊登入按鈕
    ↓
LoginScreen 的 Button 觸發 onClick 回調
    ↓
LoginRoute 中的 onLoginClick 被調用
    ↓
viewModel.onLoginClick(onLoginSuccess) 被調用
    ↓
ViewModel 驗證輸入
    ↓
ViewModel 更新狀態：isLoggingIn = true（顯示加載動畫）
    ↓
Compose 重新繪製，按鈕顯示加載動畫
    ↓
ViewModel 在協程中調用 userRepository.loginUser()
    ↓
Repository 查詢 Firestore 數據庫
    ↓
數據庫返回用戶信息或 null
    ↓
ViewModel 根據結果更新狀態：
    - 成功：isLoggingIn = false，調用 onLoginSuccess()
    - 失敗：isLoggingIn = false，loginError = "帳號或密碼錯誤"
    ↓
Compose 重新繪製
    ↓
如果成功，LoginRoute 調用 onLogin()，導航到首頁
如果失敗，顯示錯誤訊息
```

---

## 完整流程圖

```
┌─────────────────────────────────────────────────────────────┐
│ 用戶界面 (LoginScreen)                                       │
│ ┌───────────────────────────────────────────────────────┐   │
│ │ 帳號輸入框: [john        ]                             │   │
│ │ 密碼輸入框: [••••        ]                             │   │
│ │ 錯誤訊息: (無)                                         │   │
│ │ [登入按鈕]  [沒有帳號？點擊註冊]                       │   │
│ └───────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                          ↑
                          │ 用戶操作
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ 橋接層 (LoginRoute)                                          │
│ - 獲取 ViewModel                                             │
│ - 連接 ViewModel 方法和 Screen 回調                          │
│ - 處理 Toast、Context 等 Android API                        │
└─────────────────────────────────────────────────────────────┘
                          ↑
                          │ 回調
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ 業務邏輯層 (LoginViewModel)                                  │
│                                                              │
│ onLoginClick() {                                            │
│   1. 驗證輸入                                               │
│   2. 更新狀態：isLoggingIn = true                           │
│   3. 在協程中調用 Repository                               │
│   4. 根據結果更新狀態                                       │
│   5. 調用回調函數                                           │
│ }                                                            │
└─────────────────────────────────────────────────────────────┘
                          ↑
                          │ 調用
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ 數據層 (UserRepository)                                      │
│                                                              │
│ loginUser(account, password) {                              │
│   1. 查詢 Firestore 中是否存在該帳號                        │
│   2. 驗證密碼是否正確                                       │
│   3. 返回 User 對象或 null                                  │
│ }                                                            │
└─────────────────────────────────────────────────────────────┘
                          ↑
                          │ 查詢
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ 數據庫 (Firestore)                                           │
│                                                              │
│ users 集合:                                                 │
│ ┌──────────────────────────────────────────────────────┐   │
│ │ 文件 ID: user123                                     │   │
│ │ {                                                    │   │
│ │   account: "john",                                   │   │
│ │   password: "hashed_password_123",                   │   │
│ │   ...                                                │   │
│ │ }                                                    │   │
│ └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

**請查看第二部分：VIEWMODEL_TUTORIAL_PART2.md**
