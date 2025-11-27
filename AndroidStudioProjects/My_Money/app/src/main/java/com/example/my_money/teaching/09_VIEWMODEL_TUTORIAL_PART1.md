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

```
1. 狀態分散 - 每個 UI 都要管理自己的狀態
2. 代碼重複 - 多個頁面都需要登入，代碼會重複
3. 難以測試 - UI 層混合了業務邏輯，難以單獨測試
4. 屏幕旋轉問題 - 手機旋轉時，狀態會丟失
5. 性能問題 - Repository 在 UI 層創建，會隨著 Compose 重組而重複創建
```

**解決方案：使用 ViewModel**

ViewModel 由系統管理，屏幕旋轉時不會重新創建，狀態會保留。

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
  - 屏幕旋轉時，ViewModel 不會重新創建

---

### 4️⃣ LoginScreen.kt - UI 層

**職責：** 純 UI 組件，負責顯示和接收用戶操作

```kotlin
@Composable
fun LoginScreen(
    uiState: LoginUiState,                    // 接收狀態
    onAccountChanged: (String) -> Unit,       // 帳號變化回調
    onPasswordChanged: (String) -> Unit,      // 密碼變化回調
    onLoginClick: () -> Unit,                 // 登入點擊回調
    onRegisterClick: () -> Unit,              // 註冊點擊回調
    // ... 其他參數
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // 帳號輸入框
        OutlinedTextField(
            value = uiState.account,           // 顯示目前的帳號
            onValueChange = onAccountChanged,  // 輸入時呼叫回調
            label = { Text("帳號") }
        )
        
        // 密碼輸入框
        OutlinedTextField(
            value = uiState.password,          // 顯示目前的密碼
            onValueChange = onPasswordChanged,  // 輸入時呼叫回調
            label = { Text("密碼") }
        )
        
        // 錯誤訊息（條件顯示）
        if (uiState.loginError != null) {
            Text(
                text = uiState.loginError,
                color = Color.Red
            )
        }
        
        // 登入按鈕
        Button(onClick = onLoginClick) {
            Text("登入")
        }
    }
}
```

**關鍵點：**
- 只負責 UI 展示
- 接收狀態作為參數
- 通過回調將用戶操作傳遞給上層
- 不知道 ViewModel 的存在

---

## 交互過程詳解

### 場景：使用者輸入帳號 "user123"

#### 步驟 1：使用者在 UI 輸入
```
OutlinedTextField(
    value = uiState.account,
    onValueChange = onAccountChanged,  // 當使用者輸入時，呼叫這個函數
)
```

#### 步驟 2：LoginRoute 傳遞給 ViewModel
```
onAccountChanged = { newValue ->
    loginViewModel.onAccountChanged(newValue)
}
```

#### 步驟 3：ViewModel 更新狀態
```
fun onAccountChanged(newValue: String) {
    uiState = uiState.copy(account = newValue)
}
```

#### 步驟 4：Compose 自動偵測變化
```
var uiState by mutableStateOf(LoginUiState())
// mutableStateOf 會告訴 Compose：「狀態改變了！」
```

#### 步驟 5：LoginRoute 重新執行
```
val uiState = loginViewModel.uiState  // 取得新的狀態
```

#### 步驟 6：LoginScreen 重新組合
```
OutlinedTextField(
    value = uiState.account,  // 現在是 "user123"
)
```

#### 步驟 7：使用者看到畫面更新
```
OutlinedTextField 顯示 "user123"
```

---

## 總結

### 核心概念

1. **ViewModel 是中間人** - 連接 UI 層和數據層
2. **狀態集中管理** - 所有 UI 狀態都在 UiState 中
3. **不可變性** - 使用 `copy()` 創建新狀態
4. **異步操作** - 使用 `viewModelScope.launch` 進行協程操作
5. **回調模式** - UI 層通過回調將操作傳遞給 ViewModel
6. **系統管理** - ViewModel 由系統管理，屏幕旋轉時不會重新創建

---

**最後更新**：2024-11-13
