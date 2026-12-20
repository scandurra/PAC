package com.example.tut6.kmp

/**
 * iOS: println di Kotlin, che compare nella console di Xcode (Debug area). Per scrivere nel log
 * di sistema (Console.app) si userebbe os_log o NSLog con le API di Apple.
 */
actual fun writeToPlatformLog(level: LogLevel, tag: String, message: String, error: Throwable?) {
    val letter = when (level) {
        LogLevel.DEBUG -> "D"
        LogLevel.INFO -> "I"
        LogLevel.WARN -> "W"
        LogLevel.ERROR -> "E"
    }
    println("$letter/$tag: $message")
    if (error != null) println(error.stackTraceToString())
}
