package com.example.tut6.kmp

import android.util.Log

/** Android: Logcat, con lo stack trace se c'e' un errore. */
actual fun writeToPlatformLog(level: LogLevel, tag: String, message: String, error: Throwable?) {
    val priority = when (level) {
        LogLevel.DEBUG -> Log.DEBUG
        LogLevel.INFO -> Log.INFO
        LogLevel.WARN -> Log.WARN
        LogLevel.ERROR -> Log.ERROR
    }
    val text = if (error == null) message else message + "\n" + error.stackTraceToString()
    Log.println(priority, tag, text)
}
