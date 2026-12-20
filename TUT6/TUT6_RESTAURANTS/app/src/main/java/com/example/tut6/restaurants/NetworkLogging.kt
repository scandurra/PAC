package com.example.tut6.restaurants

import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Scrive nel log ogni richiesta HTTP: quando parte, il codice della risposta e quanto ci ha
 * messo, oppure l'eccezione se il server non risponde. Non scrive mai il contenuto (corpo e
 * header) delle richieste e delle risposte.
 *
 * Per "Server non raggiungibile" e' il messaggio piu' utile: dice a quale indirizzo e con quale
 * errore (ConnectException, SocketTimeoutException, UnknownServiceException per l'HTTP in chiaro...).
 */
class LoggingInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val what = "${request.method} ${request.url}"
        AppLog.d("Network", "-> $what")
        val start = System.nanoTime()
        try {
            val response = chain.proceed(request)
            val line = "<- ${response.code} $what (${elapsedMs(start)} ms)"
            if (response.isSuccessful) AppLog.i("Network", line) else AppLog.w("Network", line)
            return response
        } catch (e: IOException) {
            if (chain.call().isCanceled()) {
                // Annullata dall'app (per esempio una nuova ricerca): non e' un errore
                AppLog.d("Network", "-- $what annullata dopo ${elapsedMs(start)} ms")
            } else {
                AppLog.e(
                    "Network",
                    "!! $what fallita dopo ${elapsedMs(start)} ms: ${e.javaClass.simpleName}: ${e.message}"
                )
            }
            throw e
        }
    }

    private fun elapsedMs(start: Long) = (System.nanoTime() - start) / 1_000_000
}
