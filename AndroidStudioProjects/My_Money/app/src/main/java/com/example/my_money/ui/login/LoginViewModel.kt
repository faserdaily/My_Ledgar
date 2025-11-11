package com.example.my_money.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// ============================================================================
// ViewModel (LoginViewModel)
// ============================================================================
// 以 MVVM 管理首頁登入畫面的狀態。後續若要接入驗證 API，可在此進一步擴充。
// 設計原理：
// 1. 使用 mutableStateOf 搭配 compose-snapshot，讓 UI 自動追蹤狀態變化
// 2. 提供 onAccountChanged/onPasswordChanged 回呼，集中處理驗證或格式化邏輯
// 3. 將導頁/登入結果交回上層（LoginRoute），維持 ViewModel 的單一責任
// ============================================================================
class LoginViewModel : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onAccountChanged(newValue: String) {
        uiState = uiState.copy(account = newValue)
    }

    fun onPasswordChanged(newValue: String) {
        uiState = uiState.copy(password = newValue)
    }
}

