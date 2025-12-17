# 04｜FireStore_Data_Base：資料模型、集合命名、查詢策略（以 User/Transaction 為例）

本篇以你專案現況為準，整理 Firestore 的三件事：

- **集合命名（collection）**
- **資料模型欄位（document schema）**
- **查詢策略（query strategy）**

範例來源：

- `UserRepository`：`app/src/main/java/com/example/my_money/data/repositories/UserRepository.kt`
- `TransactionRepository`：`app/src/main/java/com/example/my_money/data/repositories/TransactionRepository.kt`
- 模型：`data/models/UserModel.kt`、`data/models/TransactionModel.kt`

---

## 1. 本專案的集合命名（目前已出現）

### 1.1 `users`

來源：`UserRepository`

- `collectionName = "users"`
- 用 Firestore **自動產生** document id（`add(...)` 回傳的 `docRef.id`）

### 1.2 `transactions`

來源：`TransactionRepository`

- `collectionName = "transactions"`
- 用 Firestore **自動產生** document id（`addDocument(...)` 回傳 id）

> 其他集合（例如 accounts/categories）也存在於專案，但本篇只以 `users/transactions` 兩個 repo 作為示範核心。

---

## 2. 資料模型（Schema）如何映射到 Firestore

### 2.1 User（`users/{userId}`）

模型：`data/models/UserModel.kt`

實際寫入欄位（`User.toMap()`）：

- `account: String`
- `password: String`
- `passwordType: String`（`"PLAIN"` / `"ENCRYPTED"`）

要點：

- `id` 不寫進 document 內容，而是使用 Firestore document id 作為 `User.id`
- `fromMap(id, data)` 會把 document id 帶回 `User(id = ...)`
- `passwordType` 做了向後相容：預設值為 `"PLAIN"`

### 2.2 Transaction（`transactions/{transactionId}`）

模型：`data/models/TransactionModel.kt`

實際寫入欄位（`Transaction.toMap()`）：

- `userId: String`
- `userAccount: String`
- `amount: Double`
- `type: String`（`"INCOME"` / `"EXPENSE"`）
- `categoryId: String`
- `accountId: String`（本模型是 nullable，但 `toMap()` 會寫成空字串 `""`）
- `paymentMethod: String`
- `status: String`
- `date: Any`（預設 `FieldValue.serverTimestamp()`）
- `notes: String`（nullable，但 `toMap()` 會寫 `""`）
- `createdAt: Any`（預設 `FieldValue.serverTimestamp()`）
- `updatedAt: Any`（nullable，但 `toMap()` 會寫 `""`；更新時 repo 會改用 serverTimestamp）

要點：

- `id` 一樣不寫進 document，靠 document id 回填
- 你目前對 nullable 欄位的策略是：**一律寫空字串**（`""`）而不是不寫欄位
  - 優點：欄位固定存在，UI 讀取時不容易 NPE
  - 缺點：查詢/過濾時要同時考慮 `null`、`""`、或真正值，容易增加規則成本

---

## 3. Repository 如何封裝 Firestore（兩種風格）

### 3.1 直接操作 FirebaseFirestore：`UserRepository`

做法：

- repo 內部持有 `FirebaseFirestore.getInstance()`
- 直接寫 query：
  - `.collection("users").whereEqualTo("account", account).limit(1).get().await()`

優點：

- 直覺、功能彈性最大（想怎麼查就怎麼查）

缺點：

- Firestore 操作散在各 repo；若要統一錯誤處理/日誌/重試策略，要逐個修

### 3.2 封裝底層 CRUD：`TransactionRepository` → `FirestoreRepository`

做法：

- `TransactionRepository` 不直接碰 `FirebaseFirestore`
- 改呼叫底層 `FirestoreRepository.addDocument/getDocuments/getDocument/...`

優點：

- CRUD 行為集中管理（錯誤處理、回傳型態一致）
- 新 repo 可以快速套用相同的 CRUD 模式

缺點（以目前實作而言）：

- `FirestoreRepository.getDocuments()` 是「整包拿回來」；若你需要複雜 query（where/orderBy/limit），這層目前沒有提供對應 API

---

## 4. 查詢策略（以目前專案為準）

### 4.1 User：用 `account` 做查詢鍵（登入/註冊）

#### 註冊（`registerUser`）

- 先查 `users` 是否存在 `account == account`
- 再查是否存在 `account == "del_$account"`（避免被軟刪除的帳號重新註冊）

#### 登入（`loginUser`）

- 先查 `account == account`
- 找不到才去查 `account == "del_$account"`，但目前找到「已刪除帳號」也直接回 `null`

這代表目前的查詢策略是：

- **account 欄位要唯一**（雖然 Firestore 沒有強制唯一，靠程式邏輯維護）
- 軟刪除用 `"del_"` 前綴做命名規則，而不是另開 `deleted` 欄位或子集合

### 4.2 Transaction：先「全取」再客戶端篩選（重要取捨）

`TransactionRepository.getTransactionsByUserId(userId)` 的策略是：

- 先 `getAllTransactions()`（= 讀取 `transactions` 整個集合）
- 再 `filter { it.userId == userId }`
- 最後用 `date` 排倒序

優點：

- 實作最簡單，repo 不需要設計複雜 query

缺點（規模一大會出事）：

- **讀取量會隨集合大小線性成長**：使用者越多/交易越多，越慢越貴
- 無法利用 Firestore index 的效率（where/orderBy/limit 在伺服器端完成）

---

## 5. 命名與查詢的建議（以你現況的「下一步」為導向）

### 5.1 建議把「查詢條件」變成伺服器端 query（Transaction）

目前的目標是不要再全取：

- 用 `whereEqualTo("userId", userId)` 在 Firestore 端過濾
- 再搭配 `orderBy("date", DESC)` / `limit(...)`

這會需要：

- 你的底層 `FirestoreRepository` 增加 query 版 API（或 TransactionRepository 直接用 FirebaseFirestore 寫查詢）
- Firestore console 可能會要求建立 composite index（依你實際 query 組合）

### 5.2 軟刪除的資料設計（User）

你目前用 `account = "del_$account"` 做軟刪除標記：

- 好處：不用多欄位
- 代價：所有跟 account 相關的查詢/顯示/規則，都要處理 `del_` 前綴

若後續要強化一致性，常見做法是新增欄位，例如：

- `status: "ACTIVE" | "DELETED"`
- 或 `isDeleted: Boolean`

但這屬於「架構演進」，不是本篇要改程式；本篇先理解現況規則即可。


