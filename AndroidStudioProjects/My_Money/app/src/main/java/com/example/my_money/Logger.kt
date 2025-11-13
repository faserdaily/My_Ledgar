package com.example.my_money

import android.app.Application
import android.content.Context
import android.util.Log
import android.widget.Toast

// 日誌工具類別：使用 object 單例模式，因為整個應用只需要一個日誌實例
// 提供統一的日誌輸出和 Toast 顯示功能
object Logger {

    private const val DEFAULT_TAG = "tag"
    private const val NULL_CONTEXT_MESSAGE = "It's Null"
    private const val TOAST_DURATION = Toast.LENGTH_SHORT
    
    // 使用 @Volatile 確保多線程環境下的可見性，避免快取問題
    // 使用 applicationContext 而不是 Activity Context，避免記憶體洩漏
    @Volatile
    private var appContext: Context? = null  // Context?：應用程式上下文，可能為 null
    
    // 初始化時保存 applicationContext，因為它與應用程式生命週期一致，不會造成洩漏
    fun init(context: Context) {
        appContext = context.applicationContext
    }
    
    private fun getContext(): Context? {  // Context?：返回應用程式上下文，可能為 null
        return appContext
    }

    // 統一的日誌方法：可以選擇輸出 Log 或顯示 Toast，提供靈活性
    // 使用預設參數簡化調用，大多數情況下只需要傳入 message
    fun log(
        message: Any?,
        context: Context? = null,
        Lonoff: Boolean = true,
        Tonoff: Boolean = false,
        tag: String = DEFAULT_TAG
    ) {
        val messageStr: String = message.toString()  // String：轉換後的訊息字串

        // 預設開啟 Log 輸出，方便開發時除錯
        if (Lonoff) {
            Log.d(tag, messageStr)
        }

        // Toast 預設關閉，只在需要時開啟，避免干擾使用者
        if (Tonoff) {
            // 優先使用傳入的 context，如果沒有則使用保存的 appContext
            val toastContext: Context? = context ?: getContext()  // Context?：用於顯示 Toast 的上下文，可能為 null
            if (toastContext != null) {
                Toast.makeText(toastContext, messageStr, TOAST_DURATION).show()
            } else {
                // 如果沒有可用的 Context，記錄警告而不是崩潰
                Log.w(tag, NULL_CONTEXT_MESSAGE)
            }
        }
    }
}

// Application 子類別：在應用啟動時初始化 Logger
// 這樣可以確保 Logger 在整個應用生命週期中都可用
class LoggerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Logger.init(this)
    }
}
