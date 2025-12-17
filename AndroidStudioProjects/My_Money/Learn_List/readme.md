# Learn_List（教學索引）

這個資料夾用來放「符合 `My_Money` 專案現況」的教學文件。每篇教學都以 **實際專案檔案**做說明與範例，避免抽象名詞堆疊。

## 目錄

- **01_MVVM.md**：本專案的 MVVM 架構解說與實例（從 `MainActivity` / `AppNavHost` 一路追到 `Repository`）
- **02_UserSession.md**：本專案如何用 `UserSession` 跨畫面共用目前登入者（單例、寫入/讀取點、限制與改良方向）
- **03_Navigation_and_Route.md**：本專案的 Navigation + Route 分層（為什麼拆三層、各層職責、資料/事件流向）
- **04_FireStore_Data_Base.md**：Firestore 資料模型/集合命名與查詢策略（以 `UserRepository`、`TransactionRepository` 為例）
- **05_ViewModel.md**：ViewModel 的狀態建模（`UiState`、一次性事件、錯誤/Loading）與本專案實例整理


## 後續文件（先預留方向）

下一步如果要擴充教學檔，建議接著做：

- Firestore 資料模型/集合命名與查詢策略（以 `UserRepository`、`TransactionRepository` 為例）
- ViewModel 狀態建模（`UiState`、一次性事件、錯誤/Loading）