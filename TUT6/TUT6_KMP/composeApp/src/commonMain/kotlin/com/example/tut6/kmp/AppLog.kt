package com.example.tut6.kmp

/** Gravita' di un messaggio, dalla meno alla piu' importante. */
enum class LogLevel { DEBUG, INFO, WARN, ERROR }

/** Dove finiscono i messaggi: il log della piattaforma, oppure (nei test) una lista. */
fun interface LogSink {
    fun write(level: LogLevel, tag: String, message: String, error: Throwable?)
}

/**
 * expect/actual: il codice comune sa COSA scrivere, ogni piattaforma sa DOVE.
 *  - Android: Logcat (androidMain/AppLog.android.kt)
 *  - iOS: console di Xcode (iosMain/AppLog.ios.kt)
 *  - Desktop: terminale, con l'ora (jvmMain/AppLog.jvm.kt)
 */
expect fun writeToPlatformLog(level: LogLevel, tag: String, message: String, error: Throwable?)

/** Il LogSink normale dell'app: passa dall'actual della piattaforma. */
object PlatformLogSink : LogSink {
    override fun write(level: LogLevel, tag: String, message: String, error: Throwable?) =
        writeToPlatformLog(level, tag, message, error)
}

/**
 * Il log dell'app, uguale su Android, iOS e desktop: un solo punto da cui passano tutti i messaggi.
 *
 * Ogni messaggio ha un componente (App, Permissions, ...) e il tag e' "TUT6KMP.<componente>".
 * In Logcat si filtra con `tag~:TUT6KMP`; nella console di Xcode e nel terminale compare
 * come `I/TUT6KMP.App: ...` (la lettera e' il livello: D, I, W, E).
 *
 * Livelli: DEBUG per i dettagli, INFO per gli eventi (avvio, permesso richiesto), WARN per i
 * problemi previsti, ERROR per quelli che non dovrebbero succedere. Non si scrivono mai dati personali.
 */
object AppLog {
    private const val TAG_PREFIX = "TUT6KMP"

    /** Dove scrivere. Per mandare il log altrove (file, server) basta un altro LogSink. */
    var sink: LogSink = PlatformLogSink

    /** I messaggi meno gravi di questo si scartano (su Android: INFO nelle build di rilascio). */
    var minLevel: LogLevel = LogLevel.DEBUG

    fun d(component: String, message: String) = log(LogLevel.DEBUG, component, message, null)

    fun i(component: String, message: String) = log(LogLevel.INFO, component, message, null)

    fun w(component: String, message: String, error: Throwable? = null) =
        log(LogLevel.WARN, component, message, error)

    fun e(component: String, message: String, error: Throwable? = null) =
        log(LogLevel.ERROR, component, message, error)

    private fun log(level: LogLevel, component: String, message: String, error: Throwable?) {
        if (level < minLevel) return
        sink.write(level, "$TAG_PREFIX.$component", message, error)
    }
}
