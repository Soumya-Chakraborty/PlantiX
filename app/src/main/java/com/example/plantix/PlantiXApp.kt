package com.example.plantix

import android.app.Application
import android.os.StrictMode
import com.example.plantix.utils.LocalLogger

class PlantiXApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        LocalLogger.init(this)
        enableDebugStrictMode()

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            LocalLogger.logCrash(
                tag = "Crash",
                message = "Uncaught exception on thread ${thread.name}",
                throwable = throwable
            )
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    private fun enableDebugStrictMode() {
        if (!BuildConfig.DEBUG) return
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build()
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build()
        )
    }

    companion object {
        @Volatile
        lateinit var instance: PlantiXApp
            private set
    }
}
