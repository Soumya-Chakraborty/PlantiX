package com.example.plantix.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LocalLogger {
    private const val LOG_DIR = "logs"
    private const val APP_LOG_FILE = "app.log"
    private val lock = Any()
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun d(tag: String, message: String) = log("D", tag, message, null)
    fun i(tag: String, message: String) = log("I", tag, message, null)
    fun w(tag: String, message: String, throwable: Throwable? = null) = log("W", tag, message, throwable)
    fun e(tag: String, message: String, throwable: Throwable? = null) = log("E", tag, message, throwable)

    fun logCrash(tag: String, message: String, throwable: Throwable) {
        log("E", tag, message, throwable, crashOnly = true)
    }

    private fun log(
        level: String,
        tag: String,
        message: String,
        throwable: Throwable?,
        crashOnly: Boolean = false
    ) {
        when (level) {
            "D" -> Log.d(tag, message, throwable)
            "I" -> Log.i(tag, message, throwable)
            "W" -> Log.w(tag, message, throwable)
            "E" -> Log.e(tag, message, throwable)
            else -> Log.d(tag, message, throwable)
        }

        val context = appContext ?: return
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
        val line = buildString {
            append(timestamp)
            append(" ")
            append(level)
            append("/")
            append(tag)
            append(": ")
            append(message)
            if (throwable != null) {
                append("\n")
                append(Log.getStackTraceString(throwable))
            }
            append("\n")
        }

        synchronized(lock) {
            val logDir = File(context.filesDir, LOG_DIR)
            if (!logDir.exists()) {
                logDir.mkdirs()
            }
            if (crashOnly) {
                val crashFile = File(logDir, "crash_${System.currentTimeMillis()}.log")
                crashFile.appendText(line)
            } else {
                val appFile = File(logDir, APP_LOG_FILE)
                appFile.appendText(line)
            }
        }
    }
}
