# 02｜UserSession：如何跨畫面共用目前登入者

本篇只描述 **本專案現況**：用 `UserSession.kt` 在不同畫面之間共用「目前登入者」。

---

## 1. `UserSession` 是什麼

檔案：`app/src/main/java/com/example/my_money/data/UserSession.kt`

`UserSession` 是 Kotlin 的 `object`：

- `object` = **單例（Singleton）**
- App 同一個 Process 內只會有 **一份實例**
- 任何地方 `import UserSession` 讀寫的都是同一份資料

因此它可以做到：

- **跨畫面共用**：Login 寫入 → Home 讀取
- **跨 ViewModel/Route 共用**：任何 ViewModel/Route 都能讀

---

## 2. 專案裡的使用流程（寫入 → 讀取 → 清除）

### 2.1 登入成功時寫入

位置：`LoginViewModel`（登入成功分支）

做法：

- 取得使用者資料後呼叫 `UserSession.setCurrentUser(userId, account)`
- 這會把：
  - `currentUserId`
  - `currentUserAccount`
  存在單例的記憶體欄位中

### 2.2 其他畫面讀取（把 userId 帶進 ViewModel）

位置：`HomeRoute`

做法：

- 用 `UserSession.currentUserId/currentUserAccount` 建立 `HomeViewModel(...)`
- 你的 `HomeRoute` 是用 `ViewModelProvider.Factory` 來把參數塞進 `HomeViewModel`

這樣 Home 的資料查詢（例如 `loadTransactions()`）就能用 `userId` 進行過濾。

### 2.3 登出時清除

位置：`AppNavHost` 的 `onSignOut`

做法：

- 呼叫 `UserSession.clearCurrentUser()`
- 再導航回 `Login`，並清空 back stack（避免返回鍵回到已登入畫面）

---

## 3. 它為什麼能「跨畫面」？

因為 Compose 的「畫面」其實是同一個 App Process 內不同 Composable 的切換。

`UserSession` 的資料存在：

- **同一個 Process 的記憶體**
- **同一個單例物件**

所以只要 Process 沒被殺，資料就一直在。

---

## 4. 限制（一定要知道）

- **不持久化**：App 被系統殺掉、或使用者強制關閉後重開，`UserSession` 會回到預設值（空字串）
- **不是安全存儲**：它只是記憶體變數，不適合存敏感資訊（例如 token/密碼）
- **沒有「狀態監聽」機制**：目前是普通 var，UI 不會自動因它改變而更新（除非你另外把它接成 Compose State/Flow）

---

## 5. 什麼時候適合用它（以本專案來說）

- 只需要在「單次 App 執行期間」共享登入者（例如：把 `userId` 傳給 Home/Transaction/Account）
- 專案尚未導入 DI（Hilt）或持久化登入狀態（DataStore / Firebase Auth 狀態）

---

## 6. 常見改良方向（先列方向，後續可再寫一篇）

- **持久化登入狀態**：用 DataStore/SharedPreferences 存 userId，啟動時讀回
- **用 Firebase Auth 狀態當真實來源**：啟動時判斷是否已登入，決定 startDestination
- **把 Session 改成可觀察狀態**：例如用 `StateFlow` 暴露 session，讓 UI/VM 能訂閱變化


