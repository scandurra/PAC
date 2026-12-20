package com.example.tut6.restaurants

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import retrofit2.HttpException

/**
 * Controlla i dati di un piatto scritti dall'utente; null se non sono validi.
 * La virgola nel nome non e' ammessa: con un solo piatto il server Spring la
 * userebbe per spezzare il nome in due.
 */
fun parsePiatto(name: String, price: String): Piatto? {
    val nome = name.trim()
    val prezzo = price.trim().replace(',', '.').toDoubleOrNull()
    if (nome.isEmpty() || ',' in nome) return null
    if (prezzo == null || !prezzo.isFinite() || prezzo < 0) return null
    return Piatto(nome, prezzo)
}

/** Il messaggio da mostrare per gli errori previsti; gli altri vengono rilanciati. */
fun errorMessage(e: Exception): String = when (e) {
    is IOException -> "Server non raggiungibile"
    is HttpException -> "Errore HTTP ${e.code()}"
    // SerializationException estende IllegalArgumentException: va controllata prima
    is SerializationException -> "Risposta non valida"
    is IllegalArgumentException -> "Richiesta non valida"
    else -> throw e
}

/**
 * Scrive nel log un'operazione fallita e restituisce il messaggio per l'utente (errorMessage).
 * Rete e risposte HTTP di errore sono eventi normali (WARN, senza stack trace); gli altri errori
 * sono ERROR con lo stack trace. Una richiesta annullata di proposito non e' un errore: si rilancia.
 */
fun reportError(component: String, action: String, e: Exception): String {
    if (e is CancellationException) throw e
    val text = "$action: errore ${e.javaClass.simpleName}: ${e.message}"
    if (e is IOException || e is HttpException) AppLog.w(component, text) else AppLog.e(component, text, e)
    return errorMessage(e)
}

/**
 * Trasforma l'indirizzo scritto nelle Impostazioni in quello da dare a Retrofit; null se non e'
 * valido. Ci vuole http:// o https:// ("10.0.2.2:8085" da solo non e' un indirizzo) e Retrofit
 * pretende che finisca con "/": lo si aggiunge. Query e frammento non hanno senso in un
 * indirizzo base.
 */
fun normalizeBaseUrl(text: String): String? {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return null
    val url = (if (trimmed.endsWith("/")) trimmed else "$trimmed/").toHttpUrlOrNull()
        ?: return null
    if (url.query != null || url.fragment != null) return null
    return url.toString()
}
