# 📚 My Money 專案學習指南

## 🎯 學習目標

這份指南會用**最簡單的方式**解釋 MVVM 架構，讓你從「看不懂」到「完全理解」。

---

## 📖 第一部分：用最簡單的方式理解 MVVM

### 🏠 用「餐廳」比喻 MVVM

想像你在一家餐廳：

```
┌─────────────────────────────────────────┐
│  顧客（使用者）                         │
│  看到菜單（UI），點餐（操作）            │
└─────────────────────────────────────────┘
           ↓
┌─────────────────────────────────────────┐
│  服務生（Route）                         │
│  接收點餐，傳給廚房，把菜端給顧客        │
└─────────────────────────────────────────┘
           ↓
┌─────────────────────────────────────────┐
│  廚房（ViewModel）                      │
│  決定怎麼做菜，管理食材狀態              │
└─────────────────────────────────────────┘
           ↓
┌─────────────────────────────────────────┐
│  倉庫（Repository）                     │
│  儲存食材，提供食材                      │
└─────────────────────────────────────────┘
```

### 📦 對應到程式碼

| 餐廳 | 程式碼 | 檔案 |
|------|--------|------|
| 顧客看到菜單 | UI 顯示 | `LoginScreen.kt` |
| 服務生 | 橋接層 | `LoginRoute.kt` |
| 廚房 | 邏輯層 | `LoginViewModel.kt` |
| 食材狀態 | UI 狀態 | `LoginUiState.kt` |
| 倉庫 | 資料層 | `UserRepository.kt` |

---

## 🔄 第二部分：一個完整的流程（從使用者輸入到畫面更新）

### 場景：使用者在帳號欄位輸入 "user123"

讓我們追蹤**每一步**發生了什麼：

#### 步驟 1：使用者在 UI 輸入

```kotlin
// LoginScreen.kt（第 73-77 行）
OutlinedTextField(
    value = uiState.account,  // 顯示目前的帳號（一開始是 ""）
    onValueChange = onAccountChanged,  // 當使用者輸入時，呼叫這個函數
    label = { Text("帳號") }
)
```

**發生了什麼？**
- 使用者輸入 "u" → `onAccountChanged("u")` 被呼叫
- 使用者輸入 "us" → `onAccountChanged("us")` 被呼叫
- 使用者輸入 "user123" → `onAccountChanged("user123")` 被呼叫

#### 步驟 2：LoginRoute 傳遞給 ViewModel

```kotlin
// LoginRoute.kt（第 35 行）
onAccountChanged = viewModel::onAccountChanged,
```

**發生了什麼？**
- `onAccountChanged("user123")` 被呼叫
- 這個函數指向 `viewModel::onAccountChanged`
- 所以 `viewModel.onAccountChanged("user123")` 被執行

#### 步驟 3：ViewModel 更新狀態

```kotlin
// LoginViewModel.kt（第 26-31 行）
fun onAccountChanged(newValue: String) {
    uiState = uiState.copy(
        account = newValue,  // account 變成 "user123"
        loginError = null     // 清除錯誤訊息
    )
}
```

**發生了什麼？**
- `uiState` 原本是：`LoginUiState(account = "", password = "", ...)`
- 現在變成：`LoginUiState(account = "user123", password = "", ...)`
- **重要**：`uiState` 改變了！

#### 步驟 4：Compose 自動偵測變化

```kotlin
// LoginViewModel.kt（第 22 行）
var uiState by mutableStateOf(LoginUiState())
```

**發生了什麼？**
- `mutableStateOf` 會告訴 Compose：「狀態改變了！」
- Compose 說：「好，我需要重新畫畫面」

#### 步驟 5：LoginRoute 重新執行

```kotlin
// LoginRoute.kt（第 30 行）
val uiState: LoginUiState = viewModel.uiState  // 取得新的狀態
```

**發生了什麼？**
- `viewModel.uiState` 現在是新的狀態（account = "user123"）
- `uiState` 變數被更新

#### 步驟 6：LoginScreen 重新組合

```kotlin
// LoginScreen.kt（第 73 行）
OutlinedTextField(
    value = uiState.account,  // 現在是 "user123"
    ...
)
```

**發生了什麼？**
- `uiState.account` 現在是 "user123"
- `OutlinedTextField` 顯示 "user123"
- **使用者看到畫面更新了！**

---

## 🧩 第三部分：每個檔案的作用（用最簡單的話說）

### 1. LoginUiState.kt - 「狀態的定義」

**作用**：定義「這個畫面需要哪些資料」

```kotlin
data class LoginUiState(
    val account: String = "",      // 帳號
    val password: String = "",      // 密碼
    val loginError: String? = null // 錯誤訊息
)
```

**簡單理解**：
- 就像「表格的欄位」
- 定義了「帳號、密碼、錯誤訊息」這些欄位
- 不包含邏輯，只是資料結構

### 2. LoginViewModel.kt - 「邏輯的處理」

**作用**：處理「使用者操作後要做什麼」

```kotlin
class LoginViewModel {
    var uiState by mutableStateOf(LoginUiState())  // 持有狀態
    
    fun onAccountChanged(newValue: String) {  // 處理帳號變化
        uiState = uiState.copy(account = newValue)
    }
    
    fun onLoginClick(...) {  // 處理登入
        // 驗證、呼叫 Repository、更新狀態
    }
}
```

**簡單理解**：
- 就像「大腦」
- 接收「使用者輸入帳號」→ 更新狀態
- 接收「使用者點擊登入」→ 驗證、呼叫資料庫、更新狀態

### 3. LoginScreen.kt - 「畫面的顯示」

**作用**：顯示「畫面長什麼樣子」

```kotlin
@Composable
fun LoginScreen(
    uiState: LoginUiState,           // 接收狀態
    onAccountChanged: (String) -> Unit  // 接收處理函數
) {
    OutlinedTextField(
        value = uiState.account,        // 顯示帳號
        onValueChange = onAccountChanged // 輸入時呼叫處理函數
    )
}
```

**簡單理解**：
- 就像「畫布」
- 接收狀態 → 顯示在畫面上
- 使用者操作 → 呼叫處理函數

### 4. LoginRoute.kt - 「橋接的作用」

**作用**：連接「ViewModel」和「Screen」

```kotlin
@Composable
fun LoginRoute(...) {
    val viewModel: LoginViewModel = viewModel()  // 取得 ViewModel
    val uiState: LoginUiState = viewModel.uiState  // 取得狀態
    
    LoginScreen(
        uiState = uiState,                    // 傳狀態給 Screen
        onAccountChanged = viewModel::onAccountChanged  // 傳處理函數給 Screen
    )
}
```

**簡單理解**：
- 就像「服務生」
- 從 ViewModel 拿狀態 → 傳給 Screen
- Screen 的操作 → 傳給 ViewModel

---

## 🎓 第四部分：常見困惑解答

### ❓ 困惑 1：為什麼要分這麼多層？

**答案**：為了「各司其職」

- **Screen**：只負責「顯示」，不知道邏輯
- **ViewModel**：只負責「邏輯」，不知道 UI
- **Route**：只負責「連接」，不知道細節

**好處**：
- 修改 UI 不會影響邏輯
- 修改邏輯不會影響 UI
- 容易測試

### ❓ 困惑 2：為什麼 `LoginRoute` 要取得 `uiState`？

**答案**：因為 `LoginScreen` 需要狀態來顯示

```kotlin
// LoginScreen 需要 uiState 來顯示
fun LoginScreen(uiState: LoginUiState, ...) {
    Text(uiState.account)  // 需要狀態才能顯示
}

// 所以 LoginRoute 必須從 ViewModel 取得狀態
fun LoginRoute() {
    val uiState = viewModel.uiState  // 取得狀態
    LoginScreen(uiState = uiState)    // 傳給 Screen
}
```

**簡單理解**：
- Screen 需要資料才能顯示
- Route 從 ViewModel 拿資料
- Route 把資料傳給 Screen

### ❓ 困惑 3：為什麼 `LoginScreen` 不直接用 `viewModel()`？

**答案**：為了「解耦」和「可測試」

**不好的設計**：
```kotlin
// ❌ Screen 直接依賴 ViewModel
fun LoginScreen() {
    val viewModel = viewModel()  // 緊耦合
    Text(viewModel.uiState.account)
}
```

**問題**：
- Screen 和 ViewModel 綁在一起
- 無法測試（需要真實 ViewModel）
- 無法重用（綁定特定 ViewModel）

**好的設計**：
```kotlin
// ✅ Screen 透過參數接收
fun LoginScreen(uiState: LoginUiState) {
    Text(uiState.account)  // 只依賴資料，不依賴 ViewModel
}
```

**好處**：
- Screen 可以獨立測試（傳假的狀態）
- Screen 可以重用（不同場景傳不同狀態）
- Screen 不知道 ViewModel 的存在

### ❓ 困惑 4：`val uiState = viewModel.uiState` 是什麼意思？

**答案**：從 ViewModel 取得狀態

```kotlin
// ViewModel 持有狀態
class LoginViewModel {
    var uiState = mutableStateOf(LoginUiState())  // 持有狀態
}

// Route 取得狀態
fun LoginRoute() {
    val uiState = viewModel.uiState  // 從 ViewModel 取得狀態
    LoginScreen(uiState = uiState)    // 傳給 Screen
}
```

**簡單理解**：
- ViewModel 有一個「盒子」（uiState）
- Route 打開盒子，拿出資料
- Route 把資料傳給 Screen

---

## 📝 第五部分：建議的學習順序

### 🎯 階段一：理解基本概念（1-2 天）

1. **先看 `LoginUiState.kt`**
   - 理解「狀態是什麼」
   - 理解「data class 是什麼」

2. **再看 `LoginScreen.kt`**
   - 理解「UI 如何顯示狀態」
   - 理解「UI 如何接收操作」

3. **最後看 `LoginViewModel.kt`**
   - 理解「邏輯如何處理」
   - 理解「狀態如何更新」

### 🎯 階段二：追蹤完整流程（2-3 天）

1. **選一個簡單的操作**（例如：輸入帳號）
2. **從 UI 開始追蹤**：
   - UI 接收輸入 → 呼叫 `onAccountChanged`
   - Route 傳遞 → ViewModel 處理
   - ViewModel 更新狀態 → Compose 重組
   - UI 顯示新狀態

3. **用 Debugger 實際追蹤**：
   - 在每個函數設中斷點
   - 看資料如何流動

### 🎯 階段三：理解架構設計（3-5 天）

1. **理解為什麼要分層**
2. **理解為什麼要用 Route**
3. **理解為什麼 Screen 不直接依賴 ViewModel**

### 🎯 階段四：實際動手（持續）

1. **修改現有功能**（例如：改變 UI 樣式）
2. **新增簡單功能**（例如：新增一個按鈕）
3. **理解 Navigation**（頁面切換）

---

## 🔍 第六部分：實際追蹤範例

### 範例：使用者點擊「登入」按鈕

讓我們追蹤**每一步**：

#### 1. 使用者點擊按鈕

```kotlin
// LoginScreen.kt
Button(onClick = onLoginClick) {  // 點擊時呼叫 onLoginClick
    Text("登入")
}
```

#### 2. Route 傳遞給 ViewModel

```kotlin
// LoginRoute.kt
onLoginClick = {
    viewModel.onLoginClick(onLoginSuccess)  // 呼叫 ViewModel 的方法
}
```

#### 3. ViewModel 處理邏輯

```kotlin
// LoginViewModel.kt
fun onLoginClick(onLoginSuccess: (String) -> Unit) {
    // 1. 驗證輸入
    if (uiState.account.isBlank()) {
        uiState = uiState.copy(loginError = "請輸入帳號")
        return
    }
    
    // 2. 開始登入
    uiState = uiState.copy(isLoggingIn = true)
    
    // 3. 呼叫 Repository（資料庫）
    val user = userRepository.loginUser(account, password)
    
    // 4. 處理結果
    if (user != null) {
        onLoginSuccess(user.account)  // 成功
    } else {
        uiState = uiState.copy(loginError = "帳號或密碼錯誤")  // 失敗
    }
}
```

#### 4. 狀態更新，UI 自動更新

```kotlin
// LoginScreen.kt
if (uiState.loginError != null) {
    Text(uiState.loginError)  // 顯示錯誤訊息
}

Button(
    enabled = !uiState.isLoggingIn,  // 登入中時禁用按鈕
    ...
) {
    Text(if (uiState.isLoggingIn) "登入中..." else "登入")
}
```

---

## 💡 第七部分：學習技巧

### ✅ 技巧 1：從簡單開始

- 不要一開始就看完整的程式碼
- 先理解「輸入帳號」這個簡單流程
- 再理解「登入」這個複雜流程

### ✅ 技巧 2：實際追蹤

- 用 Debugger 設中斷點
- 看資料如何流動
- 理解每個函數的作用

### ✅ 技巧 3：畫圖理解

- 畫出資料流動圖
- 標註每個層級的職責
- 理解為什麼要這樣設計

### ✅ 技巧 4：問問題

- 「這個函數為什麼在這裡？」
- 「為什麼不直接這樣做？」
- 「這樣設計有什麼好處？」

### ✅ 技巧 5：實際動手

- 修改現有功能
- 新增簡單功能
- 理解錯誤訊息

---

## 📚 第八部分：相關文件

- **`docs/LOGIN_SCREEN_DEVELOPMENT.md`** - 登入畫面的開發流程
- **`navigation/NAVIGATION.md`** - 導航架構說明
- **`navigation/NAVIGATION_DESIGN.md`** - 導航設計原因
- **`data/DATA_MODELS.md`** - 資料模型說明

---

## 🎯 總結

### 核心概念

1. **MVVM = Model + View + ViewModel**
   - Model：資料（Repository）
   - View：UI（Screen）
   - ViewModel：邏輯（ViewModel）

2. **資料流動**
   ```
   使用者操作 → Screen → Route → ViewModel → Repository
   Repository → ViewModel → Route → Screen → 畫面更新
   ```

3. **分層的好處**
   - 各司其職
   - 容易測試
   - 容易維護

### 學習建議

1. **不要急**：理解需要時間
2. **多動手**：實際追蹤程式碼
3. **多問**：不懂就問
4. **多畫圖**：用圖理解架構

---

**記住**：MVVM 不是魔法，只是「把複雜的東西分開管理」的方法。

**最後更新**：2024-11-13

