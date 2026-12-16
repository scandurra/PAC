package com.example.tut6.restaurants

import java.io.IOException
import kotlinx.serialization.SerializationException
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
