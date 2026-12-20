package com.example.tut6.restaurants

import android.util.Log

/** Gravita' di un messaggio, dalla meno alla piu' importante. */
enum class LogLevel { DEBUG, INFO, WARN, ERROR }

/** Dove finiscono i messaggi. Nell'app e' Logcat; nei test si sostituisce con una lista. */
fun interface LogSink {
    fun write(level: LogLevel, tag: String, message: String, error: Throwable?)
}

/** Scrive in Logcat (con lo stack trace, se c'e' un errore). */
object LogcatSink : LogSink {
    override fun write(level: LogLevel, tag: String, message: String, error: Throwable?) {
        val priority = when (level) {
            LogLevel.DEBUG -> Log.DEBUG
            LogLevel.INFO -> Log.INFO
            LogLevel.WARN -> Log.WARN
            LogLevel.ERROR -> Log.ERROR
        }
        val text = if (error == null) message else message + "\n" + error.stackTraceToString()
        Log.println(priority, tag, text)
    }
}

/**
 * Il log dell'app: un solo punto da cui passano tutti i messaggi.
 *
 * Ogni messaggio ha un componente (App, Navigation, Network, Settings, Permission, List, Detail,
 * MenuSearch) e il tag in Logcat e' "Restaurants.<componente>". Per vedere solo l'app, in
 * Logcat si filtra con `tag~:Restaurants`; per un solo componente, `tag:Restaurants.Network`.
 *
 * Livelli: DEBUG per i dettagli (ogni richiesta in partenza), INFO per gli eventi (schermata
 * aperta, elenco caricato, indirizzo cambiato), WARN per i problemi previsti (server spento,
 * HTTP 404), ERROR per quelli che non dovrebbero succedere. Non si scrivono mai dati personali.
 */
object AppLog {
    private const val TAG_PREFIX = "[Restaurants]"

    /** Dove scrivere. Per mandare il log altrove (file, server) basta un altro LogSink. */
    var sink: LogSink = LogcatSink

    /** I messaggi meno gravi di questo si scartano (MainActivity: INFO nelle build di rilascio). */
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
