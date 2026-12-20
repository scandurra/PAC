package com.example.tut6.kmp

import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")

/** Desktop: terminale, con l'ora. WARN ed ERROR vanno sullo standard error. */
actual fun writeToPlatformLog(level: LogLevel, tag: String, message: String, error: Throwable?) {
    val letter = when (level) {
        LogLevel.DEBUG -> "D"
        LogLevel.INFO -> "I"
        LogLevel.WARN -> "W"
        LogLevel.ERROR -> "E"
    }
    val out = if (level >= LogLevel.WARN) System.err else System.out
    out.println("${LocalTime.now().format(timeFormat)} $letter/$tag: $message")
    error?.printStackTrace(out)
}
