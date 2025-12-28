package com.example.my_money

import android.app.Application
import android.content.Context
import android.util.Log
import android.widget.Toast

object Logger {
    private const val DEFAULT_TAG = "tag"
    private const val NULL_CONTEXT_MESSAGE = "It's Null"
    private const val TOAST_DURATION = Toast.LENGTH_SHORT

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var isDebugMode = true

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun setDebugMode(enabled: Boolean) {
        isDebugMode = enabled
    }

    private fun getContext(): Context? {
        return appContext
    }

    fun log(
        message: Any?,
        context: Context? = null,
        Lonoff: Boolean = true,
        Tonoff: Boolean = false,
        tag: String = DEFAULT_TAG
    ) {
        val messageStr: String = message.toString()

        if (Lonoff && isDebugMode) {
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

class LoggerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Logger.init(this)
    }
}
