# HomeScreen 交易列表功能進度

## ✅ 已完成

### 1. HomeScreen.kt
- ✅ 添加 `transactions: List<Transaction>` 參數
- ✅ 實現空狀態：沒有交易時顯示歡迎文字
  - "歡迎使用我的記帳本"
  - "點擊 + 按鈕新增您的第一筆交易"
- ✅ 實現有交易狀態：使用 LazyColumn 顯示交易列表
- ✅ 新增 TransactionCard 組件
  - 每筆交易都是 fillMaxWidth 的卡片
  - 顯示內容：
    - 第一行：類別名稱 | 金額（收入綠色、支出紅色）
    - 第二行：備註 | 日期（MM/dd 格式）
  - 背景色：#EFDCB2（與主題一致）
  - 陰影效果

### 2. HomeRoute.kt
- ✅ 添加 HomeViewModel 的依賴注入
- ✅ 從 ViewModel 獲取交易列表
- ✅ 傳遞給 HomeScreen

### 3. HomeViewModel.kt（新建）
- ✅ 管理交易列表狀態
- ✅ 與 TransactionRepository 交互
- ✅ 提供 loadTransactions() 方法
- ✅ 提供 refreshTransactions() 方法
- ✅ 包含加載狀態和錯誤訊息

### 4. AppNavHost.kt
- ✅ 更新 HomeRoute 呼叫（移除 transactions 參數）

### 5. Preview
- ✅ HomeScreenPreviewEmpty：展示空狀態
- ✅ HomeScreenPreviewWithTransactions：展示有交易的狀態（3 筆示例交易）

## 🧪 測試方式

### 方式 1：使用 Preview
在 Android Studio 中打開 HomeScreen.kt，可以看到兩個 Preview：
- `HomeScreenPreviewEmpty`：顯示歡迎文字
- `HomeScreenPreviewWithTransactions`：顯示交易列表

### 方式 2：運行應用並新增交易
1. 登入應用
2. 點擊底部「新增」按鈕
3. 新增一筆交易
4. 返回首頁
5. 交易列表會自動顯示

## 📝 後續改進

- [ ] 將 categoryId 改為實際的類別名稱
- [ ] 添加交易卡片的點擊事件（進入交易詳情）
- [ ] 添加下拉刷新功能
- [ ] 添加交易排序功能（按日期、金額等）
- [ ] 添加交易篩選功能（按類別、類型等）
- [ ] 優化卡片樣式和動畫

## 📂 相關文件

- `HomeScreen.kt`：UI 組件
- `HomeRoute.kt`：路由層
- `HomeViewModel.kt`：業務邏輯層
- `AppNavHost.kt`：導航配置
