# 🔍 登入流程追蹤指南

## 📋 目的

這份指南說明如何使用 Logger 追蹤登入流程，從使用者輸入帳號、密碼到完成登入（利用資料庫）的完整過程。

---

## 🏗️ MVVM 架構層級標記

所有 Logger 訊息都使用以下標記來區分不同的架構層級：

- **【導航層】** - `AppNavHost` - 導航管理層
- **【UI層】** - `LoginScreen` - 使用者介面層
- **【橋接層】** - `LoginRoute` - 橋接 Navigation 與 UI
- **【邏輯層】** - `LoginViewModel` - 業務邏輯層
- **【資料層】** - `UserRepository` - 資料存取層

---

## 🔄 完整登入流程追蹤

### 階段零：應用程式啟動與初始化

#### 1. 導航層（AppNavHost）

```
【導航層】AppNavHost composable(Login) 被呼叫 - 路由: "login"
【導航層】準備建立 LoginRoute，傳入導航回呼函數
```

**發生位置：** `AppNavHost.kt` - `composable(AppDestination.Login.route)`

**說明：**
- Navigation 系統偵測到需要顯示登入畫面
- 準備建立 `LoginRoute` 並傳入導航回呼函數

#### 2. 橋接層（LoginRoute）

```
【橋接層】LoginRoute 重新組合（Recomposition）
```

**發生位置：** `LoginRoute.kt` - `LoginRoute()` 函數開始執行

**說明：**
- `LoginRoute` 開始執行（首次或重新組合）

#### 3. 邏輯層（LoginViewModel）

```
【邏輯層】LoginViewModel 初始化完成 - Repository 已注入
```

**發生位置：** `LoginViewModel.kt` - `init` 區塊

**說明：**
- `LoginViewModel` 初始化（只會執行一次）
- `UserRepository` 已注入

#### 4. 橋接層取得狀態

```
【橋接層】從 ViewModel 取得 uiState - 帳號: "", 密碼長度: 0, 登入中: false, 錯誤: null
```

**發生位置：** `LoginRoute.kt` - 取得 `viewModel.uiState`

**說明：**
- `LoginRoute` 從 `ViewModel` 取得初始狀態
- 準備傳遞給 `LoginScreen`

#### 5. UI 層（LoginScreen）

```
【UI層】LoginScreen 開始執行（重新組合），接收 uiState - 帳號: "", 密碼長度: 0, 登入中: false, 錯誤: null
```

**發生位置：** `LoginScreen.kt` - `LoginScreen()` 函數開始執行

**說明：**
- `LoginScreen` 開始執行，接收初始狀態
- 準備顯示 UI

#### 6. 導航層完成

```
【導航層】LoginRoute 已建立並傳入導航回呼
```

**發生位置：** `AppNavHost.kt` - `LoginRoute` 建立完成後

**說明：**
- `LoginRoute` 已成功建立
- 導航回呼已傳入

---

### 階段一：使用者輸入帳號

#### 1. UI 層（LoginScreen）

```
【UI層】使用者輸入帳號: "user123" (舊值: "")
```

**發生位置：** `LoginScreen.kt` - `OutlinedTextField` 的 `onValueChange`

**說明：**
- 使用者輸入 "user123"
- Logger 記錄新值和舊值
- 呼叫 `onAccountChanged("user123")`

#### 2. 橋接層（LoginRoute）

```
【橋接層】接收帳號變化: "user123" → 傳遞給 ViewModel.onAccountChanged
```

**發生位置：** `LoginRoute.kt` - `onAccountChanged` lambda

**說明：**
- Route 接收來自 Screen 的帳號變化
- 準備傳遞給 ViewModel

#### 3. 邏輯層（LoginViewModel）

```
【邏輯層】ViewModel.onAccountChanged 被呼叫 - 新值: "user123" (舊值: "")
【邏輯層】狀態已更新 - 帳號: "user123" (從 "" 變更)
【邏輯層】狀態變化已觸發 Compose 重新組合 - mutableStateOf 會通知 Compose 重新執行相關 Composable
```

**發生位置：** `LoginViewModel.kt` - `onAccountChanged()`

**說明：**
- ViewModel 接收新帳號
- 更新 `uiState.account`
- `mutableStateOf` 偵測到變化，通知 Compose 重新組合

#### 4. Compose 重新組合流程

```
【橋接層】LoginRoute 重新組合（Recomposition）
【橋接層】從 ViewModel 取得 uiState - 帳號: "user123", 密碼長度: 0, 登入中: false, 錯誤: null
【UI層】LoginScreen 開始執行（重新組合），接收 uiState - 帳號: "user123", 密碼長度: 0, 登入中: false, 錯誤: null
```

**發生位置：** `LoginRoute.kt` 和 `LoginScreen.kt` - Compose 重新組合

**說明：**
- Compose 偵測到狀態變化，重新執行 `LoginRoute`
- `LoginRoute` 取得新的 `uiState`
- `LoginScreen` 重新組合，接收新的狀態
- UI 顯示更新後的帳號

---

### 階段二：使用者輸入密碼

#### 1. UI 層（LoginScreen）

```
【UI層】使用者輸入密碼: 長度=6 (顯示: "******")
```

**發生位置：** `LoginScreen.kt` - `OutlinedTextField` 的 `onValueChange`

**說明：**
- 使用者輸入密碼（例如 "123456"）
- Logger 記錄密碼長度（不顯示實際密碼，保護隱私）
- 呼叫 `onPasswordChanged("123456")`

#### 2. 橋接層（LoginRoute）

```
【橋接層】接收密碼變化: 長度=6 → 傳遞給 ViewModel.onPasswordChanged
```

**發生位置：** `LoginRoute.kt` - `onPasswordChanged` lambda

**說明：**
- Route 接收來自 Screen 的密碼變化
- 準備傳遞給 ViewModel

#### 3. 邏輯層（LoginViewModel）

```
【邏輯層】ViewModel.onPasswordChanged 被呼叫 - 新密碼長度: 6 (舊密碼長度: 0)
【邏輯層】狀態已更新 - 密碼長度: 6 (從 0 變更)
【邏輯層】Compose 將偵測到狀態變化並重新組合 UI
```

**發生位置：** `LoginViewModel.kt` - `onPasswordChanged()`

**說明：**
- ViewModel 接收新密碼
- 更新 `uiState.password`
- Compose 偵測到狀態變化，自動重新組合 UI

---

### 階段三：使用者點擊登入按鈕

#### 1. UI 層（LoginScreen）

```
【UI層】使用者點擊登入按鈕
【UI層】目前狀態 - 帳號: "user123", 密碼長度: 6, 登入中: false
```

**發生位置：** `LoginScreen.kt` - `Button` 的 `onClick`

**說明：**
- 使用者點擊「登入」按鈕
- Logger 記錄目前的狀態
- 呼叫 `onLoginClick()`

#### 2. 橋接層（LoginRoute）

```
【橋接層】接收登入點擊事件 → 準備呼叫 ViewModel.onLoginClick
【橋接層】目前狀態 - 帳號: "user123", 密碼長度: 6
```

**發生位置：** `LoginRoute.kt` - `onLoginClick` lambda

**說明：**
- Route 接收登入點擊事件
- 準備呼叫 ViewModel 的 `onLoginClick`

#### 3. 邏輯層（LoginViewModel）

```
【邏輯層】ViewModel.onLoginClick 被呼叫
【邏輯層】目前狀態 - 帳號: "user123", 密碼長度: 6
【邏輯層】開始驗證輸入...
【邏輯層】輸入驗證通過，開始非同步登入流程
【邏輯層】Coroutine 啟動，更新狀態為登入中...
【邏輯層】狀態已更新 - isLoggingIn: true
【邏輯層】準備呼叫 Repository.loginUser - 帳號: "user123", 密碼長度: 6
```

**發生位置：** `LoginViewModel.kt` - `onLoginClick()`

**說明：**
- ViewModel 開始處理登入邏輯
- 驗證輸入（帳號和密碼不能為空）
- 啟動 Coroutine 進行非同步操作
- 更新狀態為「登入中」
- 準備呼叫 Repository

---

### 階段四：資料庫查詢與驗證

#### 1. 資料層（UserRepository）

```
【資料層】Repository.loginUser 開始執行
【資料層】接收參數 - 帳號: "user123", 密碼長度: 6
【資料層】開始驗證帳號和密碼格式...
【資料層】格式驗證通過
【資料層】準備查詢 Firestore - Collection: "users", 查詢條件: account = "user123"
【資料層】Firestore 查詢完成 - 找到 1 筆資料
【資料層】取得文件 - ID: "abc123"
【資料層】文件資料: 存在 (account, password)
【資料層】從資料庫取得密碼: 存在 (長度: 6)
【資料層】開始比對密碼 - 輸入密碼長度: 6, 資料庫密碼長度: 6
【資料層】密碼比對成功！
【資料層】建立 User 物件 - ID: "abc123", 帳號: "user123"
【資料層】返回 User 物件
```

**發生位置：** `UserRepository.kt` - `loginUser()`

**說明：**
- Repository 接收帳號和密碼
- 驗證格式
- 查詢 Firestore 資料庫
- 比對密碼
- 建立並返回 User 物件

---

### 階段五：登入成功處理

#### 1. 邏輯層（LoginViewModel）

```
【邏輯層】Repository.loginUser 返回結果: 成功 (User: user123)
【邏輯層】登入成功！帳號: "user123", ID: "abc123"
【邏輯層】狀態已更新 - isLoggingIn: false
【邏輯層】準備呼叫 onLoginSuccess 回呼函數，參數: "user123"
【邏輯層】onLoginSuccess 回呼函數執行完成
【邏輯層】ViewModel.onLoginClick 執行完成（非同步操作已啟動）
```

**發生位置：** `LoginViewModel.kt` - `onLoginClick()` 的 Coroutine 內

**說明：**
- ViewModel 接收 Repository 返回的 User 物件
- 更新狀態（登入完成）
- 呼叫成功回呼函數

#### 2. 橋接層（LoginRoute）

```
【橋接層】登入成功回呼被觸發 - 帳號: "user123"
【橋接層】顯示 Snackbar: "登入成功！歡迎 user123"
```

**發生位置：** `LoginRoute.kt` - `onLoginSuccess` lambda

**說明：**
- Route 接收登入成功回呼
- 顯示 Snackbar 訊息

---

## 📊 資料流動圖

```
使用者輸入帳號 "user123"
    ↓
【UI層】LoginScreen.onValueChange
    ↓
【橋接層】LoginRoute.onAccountChanged
    ↓
【邏輯層】LoginViewModel.onAccountChanged
    ↓
更新 uiState.account = "user123"
    ↓
Compose 重新組合 UI
    ↓
使用者輸入密碼 "123456"
    ↓
【UI層】LoginScreen.onValueChange
    ↓
【橋接層】LoginRoute.onPasswordChanged
    ↓
【邏輯層】LoginViewModel.onPasswordChanged
    ↓
更新 uiState.password = "123456"
    ↓
Compose 重新組合 UI
    ↓
使用者點擊登入按鈕
    ↓
【UI層】LoginScreen.onClick
    ↓
【橋接層】LoginRoute.onLoginClick
    ↓
【邏輯層】LoginViewModel.onLoginClick
    ↓
驗證輸入 → 啟動 Coroutine
    ↓
【資料層】UserRepository.loginUser
    ↓
查詢 Firestore → 比對密碼
    ↓
返回 User 物件
    ↓
【邏輯層】更新狀態 → 呼叫 onLoginSuccess
    ↓
【橋接層】顯示 Toast
    ↓
完成登入
```

---

## 🔍 如何查看 Logger 輸出

### 方法一：使用 Android Studio Logcat（推薦）

1. 開啟 Android Studio
2. 點擊底部的 **Logcat** 標籤
3. **在搜尋框輸入 `LoginFlow`** ← 一次看到所有登入流程的 Log！
4. 執行應用程式並進行登入操作
5. 觀察 Logcat 中的 Logger 輸出

**進階搜尋：**
- 只看特定層級：搜尋 `LoginFlow_AppNavHost`（導航層）
- 只看特定層級：搜尋 `LoginFlow_LoginScreen`（UI 層）
- 只看特定層級：搜尋 `LoginFlow_LoginRoute`（橋接層）
- 只看特定層級：搜尋 `LoginFlow_LoginViewModel`（邏輯層）
- 只看特定層級：搜尋 `LoginFlow_UserRepository`（資料層）

### 方法二：使用 ADB Logcat

```bash
# 查看所有登入相關的 Log（推薦：使用共通前綴）
adb logcat | grep "LoginFlow"

# 只看特定層級的 Log
adb logcat | grep "LoginFlow_AppNavHost"     # 導航層
adb logcat | grep "LoginFlow_LoginScreen"     # UI 層
adb logcat | grep "LoginFlow_LoginRoute"      # 橋接層
adb logcat | grep "LoginFlow_LoginViewModel" # 邏輯層
adb logcat | grep "LoginFlow_UserRepository" # 資料層

# 使用層級標記搜尋（中文）
adb logcat | grep "【導航層】"
adb logcat | grep "【UI層】"
adb logcat | grep "【橋接層】"
adb logcat | grep "【邏輯層】"
adb logcat | grep "【資料層】"
```

---

## 📝 Logger 標籤說明

所有登入流程相關的 Logger 都使用 `LoginFlow_` 作為共通前綴，方便在 Logcat 中一次查看所有相關的 Log。

| 標籤 | 檔案 | 層級 |
|------|------|------|
| `LoginFlow_AppNavHost` | `AppNavHost.kt` | 導航層 |
| `LoginFlow_LoginScreen` | `LoginScreen.kt` | UI 層 |
| `LoginFlow_LoginRoute` | `LoginRoute.kt` | 橋接層 |
| `LoginFlow_LoginViewModel` | `LoginViewModel.kt` | 邏輯層 |
| `LoginFlow_UserRepository` | `UserRepository.kt` | 資料層 |

### 🔍 使用方式

**在 Logcat 中搜尋 `LoginFlow` 即可看到所有登入流程相關的 Log！**

這樣就不需要切換不同的 tag，一次就能看到完整的流程追蹤。

---

## 🎯 學習重點

### 1. 資料流動方向

**向下流動（使用者操作 → 資料庫）：**
- UI → Route → ViewModel → Repository → Firestore

**向上流動（資料庫 → UI 更新）：**
- Firestore → Repository → ViewModel → Route → UI

### 2. 狀態管理

- **UI 層**：不持有狀態，只顯示和接收操作
- **橋接層**：從 ViewModel 取得狀態，傳遞給 UI
- **邏輯層**：持有並管理狀態（`uiState`）
- **資料層**：不持有 UI 狀態，只處理資料

### 3. 非同步操作

- 登入操作在 `viewModelScope.launch` 中執行
- 使用 `suspend` 函數與 Firestore 互動
- 狀態更新會觸發 Compose 重新組合

### 4. 錯誤處理

- 每個層級都有錯誤處理
- Logger 會記錄異常訊息和堆疊
- 錯誤會向上傳遞並更新 UI 狀態

---

## 💡 實際操作建議

1. **執行應用程式**
2. **開啟 Logcat**
3. **輸入帳號**：觀察 UI 層 → 橋接層 → 邏輯層的 Log
4. **輸入密碼**：觀察相同的流程
5. **點擊登入**：觀察完整的登入流程
6. **追蹤資料流動**：從 UI 到資料庫，再回到 UI

---

## 📚 相關檔案

- `app/src/main/java/com/example/my_money/ui/login/LoginScreen.kt`
- `app/src/main/java/com/example/my_money/ui/login/LoginRoute.kt`
- `app/src/main/java/com/example/my_money/ui/login/LoginViewModel.kt`
- `app/src/main/java/com/example/my_money/data/repositories/UserRepository.kt`
- `app/src/main/java/com/example/my_money/Logger.kt`

---

**最後更新**：2025-11-27
