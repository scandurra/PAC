package com.example.tut6.restaurants

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * L'indirizzo usato finche' l'utente non sceglie altro: 10.0.2.2 e' il PC visto dall'emulatore;
 * porta e percorso sono quelli di Tutorato5_Restaurant_Es3.
 */
const val DEFAULT_BASE_URL = "http://10.0.2.2:8085/api/v1/"

/**
 * L'indirizzo del server scelto nella schermata Impostazioni.
 *
 * E' una sola stringa e serve gia' alla prima richiesta, quindi bastano le SharedPreferences: si
 * leggono subito, senza coroutine. Per dati piu' grandi, o da osservare nel tempo, si usano
 * DataStore o Room (slide "Ciclo di vita e Compose").
 */
object ServerSettings {

    private const val FILE = "settings"
    private const val KEY_URL = "server_url"

    private var preferences: SharedPreferences? = null

    private val _url = MutableStateFlow(DEFAULT_BASE_URL)

    /** L'indirizzo in uso: la UI lo osserva, Network lo legge a ogni richiesta. */
    val url: StateFlow<String> = _url.asStateFlow()

    /** Da chiamare in MainActivity.onCreate, prima di mostrare le schermate. */
    fun init(context: Context) {
        val saved = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        preferences = saved
        // Un valore non valido (file modificato a mano) si ignora
        _url.value = saved.getString(KEY_URL, null)?.let(::normalizeBaseUrl) ?: DEFAULT_BASE_URL
        AppLog.i(
            "Settings",
            "indirizzo del server: ${_url.value}" +
                if (_url.value == DEFAULT_BASE_URL) " (predefinito)" else " (scelto nelle Impostazioni)"
        )
    }

    /** Salva l'indirizzo e lo rende subito attivo; false se non e' valido (non cambia niente). */
    fun save(text: String): Boolean {
        val normalized = normalizeBaseUrl(text)
        if (normalized == null) {
            AppLog.w("Settings", "indirizzo non valido, ignorato: \"$text\"")
            return false
        }
        AppLog.i("Settings", "indirizzo cambiato: ${_url.value} -> $normalized")
        preferences?.edit { putString(KEY_URL, normalized) }
        _url.value = normalized
        return true
    }
}
