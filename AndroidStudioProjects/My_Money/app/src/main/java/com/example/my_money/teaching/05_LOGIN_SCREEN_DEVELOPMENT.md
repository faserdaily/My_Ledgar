# LoginScreen 開發流程與設計說明

## 📋 目錄
1. [實際功能](#實際功能)
2. [設計架構](#設計架構)
3. [關鍵決策](#關鍵決策)
4. [程式碼結構](#程式碼結構)

---

## 🚀 實際功能

### 1. 基本登入功能
- **帳號輸入**：接收使用者帳號
- **密碼輸入**：接收使用者密碼（支援顯示/隱藏）
- **登入驗證**：驗證帳號和密碼是否正確
- **錯誤提示**：顯示登入失敗的原因

### 2. 重設密碼功能
- **對話框**：彈出重設密碼對話框
- **帳號輸入**：輸入要重設密碼的帳號
- **重設邏輯**：將密碼重設為 "1111"
- **成功提示**：顯示重設成功訊息

### 3. 刪除所有使用者功能
- **確認對話框**：警告使用者此操作不可逆
- **硬刪除**：完全刪除所有使用者（包括被軟刪除的帳號）
- **會話清除**：刪除後清除當前使用者會話

### 4. Google Sign-In 功能
- **Google 登入按鈕**：啟動 Google Sign-In 流程
- **ID Token 獲取**：從 Google 獲取 ID Token
- **Firebase 認證**：使用 ID Token 進行 Firebase 認證
- **使用者建立**：自動建立或更新 Firestore 中的使用者

### 5. 計算器快捷方式
- **計算器按鈕**：在登入頁面提供計算器快捷方式
- **導航**：點擊後導航到計算器頁面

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
- **LoginRoute**：處理 ViewModel 取得、導航邏輯、Android 特定 API（Snackbar）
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

### 5. 密碼處理機制
- **明碼/暗碼並存**：支援兩種密碼儲存方式
  - `PLAIN`：明碼儲存（預設，用於開發/展示）
  - `ENCRYPTED`：SHA-256 雜湊後儲存（提高安全性）
- **註冊時選擇**：使用者可在註冊時選擇密碼類型
- **自動驗證**：登入時根據 `passwordType` 自動選擇正確的驗證方式
- **向後相容**：舊資料沒有 `passwordType` 時，預設為明碼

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

**最後更新**：2025-11-27  
**版本**：1.0
