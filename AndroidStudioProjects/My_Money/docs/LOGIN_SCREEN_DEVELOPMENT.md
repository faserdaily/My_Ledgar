# LoginScreen 開發流程與設計說明

## 📋 目錄
1. [開發順序流程](#開發順序流程)
2. [設計架構](#設計架構)
3. [關鍵決策](#關鍵決策)
4. [程式碼結構](#程式碼結構)

---

## 🚀 開發順序流程

### 階段一：基本架構建立

#### 1. 建立資料模型（UserModel.kt）
- **目的**：定義使用者資料結構
- **內容**：
  - 建立 `User` data class
  - 定義 `account` 和 `password` 欄位
  - 實作 `toMap()` 和 `fromMap()` 方法，用於 Firestore 轉換
- **設計決策**：使用明碼密碼（方便 debug 和專題展示）

#### 2. 建立 Repository 層（UserRepository.kt）
- **目的**：封裝 Firestore 操作邏輯
- **實作功能**：
  - `registerUser()` - 註冊使用者（檢查帳號唯一性）
  - `loginUser()` - 登入驗證（比對帳號和密碼）
  - `resetPassword()` - 重設密碼為 "1111"
  - `deleteAllUsers()` - 刪除所有使用者（批次刪除）
- **設計決策**：使用 Coroutines 處理非同步操作

#### 3. 建立 UI 狀態（LoginUiState.kt）
- **目的**：定義登入畫面的所有狀態
- **包含欄位**：
  - 基本輸入：`account`、`password`
  - 登入狀態：`loginError`、`isLoggingIn`
  - 重設密碼對話框：`showForgotPasswordDialog`、`forgotPasswordAccount`、`forgotPasswordError`、`forgotPasswordSuccessMessage`、`isResettingPassword`
  - 刪除使用者對話框：`showDeleteAllUsersDialog`、`isDeletingAllUsers`
- **設計決策**：使用不可變 `data class`，透過 `copy()` 更新狀態

---

### 階段二：ViewModel 層實作

#### 4. 建立 LoginViewModel.kt
- **目的**：管理 UI 狀態和業務邏輯
- **實作方法**：
  - `onAccountChanged()` - 處理帳號輸入變化，清除錯誤訊息
  - `onPasswordChanged()` - 處理密碼輸入變化，清除錯誤訊息
  - `onLoginClick()` - 執行登入驗證邏輯
  - `showForgotPasswordDialog()` / `dismissForgotPasswordDialog()` - 管理重設密碼對話框
  - `onForgotPasswordAccountChanged()` - 處理重設密碼對話框中的帳號輸入
  - `onResetPasswordClick()` - 執行密碼重設邏輯
  - `showDeleteAllUsersDialog()` / `dismissDeleteAllUsersDialog()` - 管理刪除使用者對話框
  - `onDeleteAllUsersClick()` - 執行刪除所有使用者邏輯
- **設計決策**：
  - 使用 `mutableStateOf` 搭配 Compose 自動重組
  - 使用 `viewModelScope.launch` 處理 Coroutine
  - 所有狀態更新都透過 `copy()` 方法

---

### 階段三：UI 層實作

#### 5. 建立 LoginRoute（橋接層）
- **目的**：連接導航層和 UI 層
- **功能**：
  - 取得 `LoginViewModel` 實例
  - 將 ViewModel 的狀態和方法傳遞給 `LoginScreen`
  - 處理導航事件（`onLogin`、`onRegister`）
  - 處理 Toast 顯示（需要 Context）
- **設計決策**：
  - 分離導航邏輯和 UI 邏輯
  - ViewModel 不應該知道 Android 特定 API（如 Toast）

#### 6. 建立 LoginScreen（主要 UI）
- **目的**：純 UI 組件，負責顯示和布局
- **UI 結構**：
  ```
  Column (主容器)
  ├── Text (標題)
  ├── Column (輸入欄位區)
  │   ├── OutlinedTextField (帳號)
  │   ├── OutlinedTextField (密碼)
  │   └── Text (錯誤訊息，條件顯示)
  ├── Button (登入按鈕)
  └── Column (操作按鈕區)
      ├── TextButton (註冊)
      ├── TextButton (重設密碼)
      └── TextButton (刪除所有帳號)
  ```
- **設計決策**：
  - 使用 `Column` + `spacedBy` 建構簡潔排版
  - 使用 `FocusManager` 在登入時自動收起鍵盤
  - 所有使用者操作透過 lambda 回傳

#### 7. 建立對話框組件
- **ForgotPasswordDialog**：
  - 兩階段 UI（輸入階段 / 成功階段）
  - 成功階段不允許點擊外部關閉
  - 使用 `ForgotPasswordDialogContent` 分離內容邏輯
- **DeleteAllUsersDialog**：
  - 確認對話框，警告使用者危險操作
  - 顯示刪除中狀態
  - 刪除中時禁用所有按鈕

---

### 階段四：功能擴展

#### 8. 加入登入驗證功能
- **需求**：實作登入驗證邏輯
- **實作**：
  - 在 `LoginViewModel.onLoginClick()` 中呼叫 `userRepository.loginUser()`
  - 驗證輸入（帳號和密碼不能為空）
  - 顯示錯誤訊息或成功 Toast
- **設計決策**：使用 Toast 顯示登入成功（因為主頁面尚未實作）

#### 9. 加入刪除所有帳號功能
- **需求**：在重設密碼下方加入「刪除所有帳號」功能
- **實作**：
  - 在 `LoginUiState` 中加入對話框狀態
  - 在 `LoginViewModel` 中加入刪除邏輯
  - 在 `LoginScreen` 中加入按鈕和對話框
- **設計決策**：使用批次刪除（Batch）提高效率

#### 10. 修正 Unreachable Code 警告
- **問題**：`UserRepository` 中 `try` 區塊內使用 `return` 導致警告
- **解決**：移除 `try` 區塊內的 `return`，直接返回表達式
- **保留**：中間變數以提升可讀性

---

## 🏗️ 設計架構

### MVVM 模式

```
┌─────────────────────────────────────────┐
│         AppNavHost (導航層)              │
│  ┌───────────────────────────────────┐  │
│  │      LoginRoute (橋接層)          │  │
│  │  - 取得 ViewModel                 │  │
│  │  - 連接 UI 與 ViewModel           │  │
│  │  - 處理導航事件                   │  │
│  └───────────┬───────────────────────┘  │
│              │                           │
│  ┌───────────▼───────────────────────┐  │
│  │    LoginScreen (UI 層)            │  │
│  │  - 純 UI 組件                     │  │
│  │  - 接收 uiState                   │  │
│  │  - 透過 lambda 回傳事件           │  │
│  └───────────┬───────────────────────┘  │
│              │                           │
│  ┌───────────▼───────────────────────┐  │
│  │   LoginViewModel (邏輯層)        │  │
│  │  - 管理 uiState                   │  │
│  │  - 處理業務邏輯                   │  │
│  │  - 呼叫 Repository                │  │
│  └───────────┬───────────────────────┘  │
│              │                           │
│  ┌───────────▼───────────────────────┐  │
│  │   UserRepository (資料層)        │  │
│  │  - Firestore 操作                 │  │
│  └───────────────────────────────────┘  │
└─────────────────────────────────────────┘
```

### 資料流

```
使用者輸入帳號
    ↓
LoginScreen.onAccountChanged("user123")
    ↓
LoginViewModel.onAccountChanged("user123")
    ↓
uiState = uiState.copy(account = "user123")
    ↓
Compose 自動重組
    ↓
LoginScreen 顯示新的帳號值
```

---

## 🎯 關鍵決策

### 1. 為什麼使用 MVVM 模式？
- **分層清晰**：UI、邏輯、資料各司其職
- **可測試性**：各層可獨立測試
- **可維護性**：修改一層不影響其他層

### 2. 為什麼 LoginRoute 和 LoginScreen 分離？
- **LoginRoute**：處理 ViewModel 取得、導航邏輯、Android 特定 API（Toast）
- **LoginScreen**：純 UI 組件，可重用、可測試
- **好處**：`LoginScreen` 可以在不同場景使用（測試、預覽）

### 3. 為什麼使用多個 lambda 參數？
- **明確性**：每個事件都有對應的處理函數
- **類型安全**：編譯器會檢查參數類型
- **缺點**：參數較多（11 個），未來可考慮 Sealed Class Event 模式

### 4. 為什麼對話框在 LoginScreen 中？
- **對話框是 UI 的一部分**：應該在 UI 層管理
- **狀態由 ViewModel 管理**：UI 只負責顯示
- **條件渲染**：根據 `uiState` 決定是否顯示

### 5. 為什麼使用明碼密碼？
- **專題展示需求**：方便 debug 和展示
- **生產環境不適用**：實際專案應使用加密或 Firebase Authentication

---

## 📁 程式碼結構

### 檔案組織

```
ui/login/
├── LoginScreen.kt          # UI 層：LoginRoute、LoginScreen、對話框組件
├── LoginViewModel.kt       # 邏輯層：狀態管理和業務邏輯
└── LoginUiState.kt         # 狀態定義：所有 UI 狀態欄位

data/
├── models/
│   └── UserModel.kt        # 資料模型：User data class
└── repositories/
    └── UserRepository.kt   # 資料層：Firestore 操作
```

### LoginScreen.kt 結構

```kotlin
// 1. LoginRoute（橋接層）
@Composable
fun LoginRoute(...) { ... }

// 2. LoginScreen（主要 UI）
@Composable
fun LoginScreen(...) { ... }

// 3. ForgotPasswordDialog（重設密碼對話框）
@Composable
private fun ForgotPasswordDialog(...) { ... }

// 4. ForgotPasswordDialogContent（對話框內容）
@Composable
private fun ForgotPasswordDialogContent(...) { ... }

// 5. DeleteAllUsersDialog（刪除使用者對話框）
@Composable
private fun DeleteAllUsersDialog(...) { ... }

// 6. Preview（預覽函數）
@Composable
private fun LoginScreenPreview() { ... }
```

---

## 🔄 開發流程總結

1. **資料層** → 建立 UserModel 和 UserRepository
2. **狀態層** → 建立 LoginUiState
3. **邏輯層** → 建立 LoginViewModel
4. **UI 層** → 建立 LoginRoute 和 LoginScreen
5. **對話框** → 實作重設密碼和刪除使用者對話框
6. **功能擴展** → 加入登入驗證和刪除功能
7. **程式碼優化** → 修正 Unreachable Code 警告

---

## 📝 參數說明

### LoginScreen 函數參數

| 參數 | 類型 | 說明 |
|------|------|------|
| `uiState` | `LoginUiState` | UI 狀態，包含帳號、密碼、錯誤訊息、載入狀態等所有畫面需要的資料 |
| `onAccountChanged` | `(String) -> Unit` | 當使用者在帳號欄位輸入時觸發，參數為新的帳號值 |
| `onPasswordChanged` | `(String) -> Unit` | 當使用者在密碼欄位輸入時觸發，參數為新的密碼值 |
| `onLoginClick` | `() -> Unit` | 當使用者點擊登入按鈕時觸發，執行登入驗證邏輯 |
| `onRegisterClick` | `() -> Unit` | 當使用者點擊註冊按鈕時觸發，導航到註冊頁面 |
| `onForgotPasswordClick` | `() -> Unit` | 當使用者點擊「重設密碼」按鈕時觸發，顯示重設密碼對話框 |
| `onForgotPasswordAccountChanged` | `(String) -> Unit` | 當使用者在重設密碼對話框中輸入帳號時觸發，參數為新的帳號值 |
| `onResetPasswordClick` | `() -> Unit` | 當使用者在重設密碼對話框中點擊「重設密碼」按鈕時觸發，執行密碼重設邏輯 |
| `onDismissForgotPasswordDialog` | `() -> Unit` | 當使用者關閉重設密碼對話框時觸發（點擊外部、取消按鈕或確定按鈕） |
| `onDeleteAllUsersClick` | `() -> Unit` | 當使用者點擊「刪除所有帳號」按鈕時觸發，顯示確認刪除對話框 |
| `onConfirmDeleteAllUsers` | `() -> Unit` | 當使用者在確認對話框中點擊「確定刪除」時觸發，執行刪除所有使用者邏輯 |
| `onDismissDeleteAllUsersDialog` | `() -> Unit` | 當使用者關閉刪除所有使用者對話框時觸發（點擊外部或取消按鈕） |
| `modifier` | `Modifier` | Compose 修飾符，用於調整 UI 組件的樣式、大小、位置等屬性 |

---

## 🎓 學習重點

1. **MVVM 架構**：理解分層設計的好處
2. **狀態管理**：使用 `mutableStateOf` 和 `copy()` 更新狀態
3. **單向資料流**：狀態 → UI → 事件 → ViewModel → 狀態
4. **Compose 重組**：狀態變化自動觸發 UI 更新
5. **Coroutines**：使用 `viewModelScope` 處理非同步操作
6. **對話框設計**：狀態驅動的 UI 顯示
7. **可測試性**：UI 與邏輯分離，便於單元測試

---

## 📚 相關檔案

- `app/src/main/java/com/example/my_money/ui/login/LoginScreen.kt`
- `app/src/main/java/com/example/my_money/ui/login/LoginViewModel.kt`
- `app/src/main/java/com/example/my_money/ui/login/LoginUiState.kt`
- `app/src/main/java/com/example/my_money/data/models/UserModel.kt`
- `app/src/main/java/com/example/my_money/data/repositories/UserRepository.kt`

---

**最後更新**：2024-11-13  
**版本**：1.0

