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
    
    fun init(context: Context) {
        appContext = context.applicationContext
    }
    
    private fun getContext(): Context? {
        return appContext
    }

    // 統一的日誌方法（可選擇輸出 Log 或顯示 Toast）
    fun log(
        message: Any?,
        context: Context? = null,
        Lonoff: Boolean = true,
        Tonoff: Boolean = false,
        tag: String = DEFAULT_TAG
    ) {
        val messageStr: String = message.toString()

        if (Lonoff) {
            Log.d(tag, messageStr)
        }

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
