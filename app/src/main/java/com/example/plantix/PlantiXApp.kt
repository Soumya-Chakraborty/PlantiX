package com.example.plantix

import android.app.Application
import com.example.plantix.utils.LocalLogger

class PlantiXApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        LocalLogger.init(this)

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

    companion object {
        @Volatile
        lateinit var instance: PlantiXApp
            private set
    }
}
