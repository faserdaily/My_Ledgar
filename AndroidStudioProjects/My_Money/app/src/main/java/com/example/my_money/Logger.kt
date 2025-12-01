package com.example.my_money

import android.app.Application
import android.content.Context
import android.util.Log
import android.widget.Toast

// ============================================================================
// Logger（日誌工具類別）
// ============================================================================
// 使用 object 單例模式，提供統一的日誌輸出和 Toast 顯示功能
// ============================================================================
object Logger {
    private const val DEFAULT_TAG = "tag"
    private const val NULL_CONTEXT_MESSAGE = "It's Null"
    private const val TOAST_DURATION = Toast.LENGTH_SHORT
    
    @Volatile
    private var appContext: Context? = null
    
    // 全局調試模式開關（默認開啟，生產環境應設為 false）
    @Volatile
    private var isDebugMode = true
    
    fun init(context: Context) {
        appContext = context.applicationContext
    }
    
    // 設置全局調試模式（應在應用啟動時調用一次）
    // 參數：enabled - true 表示開發環境（輸出日誌），false 表示生產環境（關閉日誌）
    fun setDebugMode(enabled: Boolean) {
        isDebugMode = enabled
    }
    
    private fun getContext(): Context? {
        return appContext
    }

    // 統一的日誌方法（可選擇輸出 Log 或顯示 Toast）
    // 參數：
    //   message - 日誌消息
    //   context - 用於 Toast 的 Context（可選，默認使用全局 Context）
    //   Lonoff - 是否輸出日誌到 Logcat（默認 true）
    //   Tonoff - 是否顯示 Toast（默認 false）
    //   tag - 日誌標籤（默認 "tag"）
    // 原理：
    //   1. 日誌輸出受全局 isDebugMode 控制（Lonoff && isDebugMode）
    //   2. Toast 顯示不受全局開關影響，獨立控制
    fun log(
        message: Any?,
        context: Context? = null,
        Lonoff: Boolean = true,
        Tonoff: Boolean = false,
        tag: String = DEFAULT_TAG
    ) {
        val messageStr: String = message.toString()

        // 日誌輸出受全局調試模式和 Lonoff 參數雙重控制
        if (Lonoff && isDebugMode) {
            Log.d(tag, messageStr)
        }

        // Toast 顯示不受全局開關影響
        if (Tonoff) {
            val toastContext: Context? = context ?: getContext()
            if (toastContext != null) {
                Toast.makeText(toastContext, messageStr, TOAST_DURATION).show()
            } else {
                Log.w(tag, NULL_CONTEXT_MESSAGE)
            }
        }
    }
}

// Application 子類別：在應用啟動時初始化 Logger
class LoggerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Logger.init(this)
    }
}
