package com.example.tut6.restaurants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** I tre stati possibili della schermata: caricamento, dati arrivati, errore. */
sealed interface RestaurantsUiState {
    data object Loading : RestaurantsUiState
    data class Success(val restaurants: List<Restaurant>) : RestaurantsUiState
    data class Error(val message: String) : RestaurantsUiState
}

class RestaurantsViewModel(
    // Una funzione e non l'API stessa: l'indirizzo del server puo' cambiare nelle Impostazioni
    private val apiProvider: () -> RestaurantApi = { Network.api }
) : ViewModel() {

    private val api get() = apiProvider()

    private val _uiState =
        MutableStateFlow<RestaurantsUiState>(RestaurantsUiState.Loading)
    val uiState: StateFlow<RestaurantsUiState> = _uiState.asStateFlow()

    /** Esito dell'ultima creazione. */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var prefix = ""
    private var loadJob: Job? = null

    init { load() }

    fun load() {
        // Conta solo l'ultima richiesta: quella precedente si annulla
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = RestaurantsUiState.Loading
            _uiState.value = try {
                val restaurants =
                    if (prefix.isEmpty()) api.getRestaurants()
                    else api.getRestaurantsByPrefix(prefix)
                AppLog.i(
                    "List",
                    "elenco caricato: ${restaurants.size} ristoranti" +
                        if (prefix.isEmpty()) "" else " (prefisso \"$prefix\")"
                )
                RestaurantsUiState.Success(restaurants)
            } catch (e: Exception) {
                RestaurantsUiState.Error(reportError("List", "caricamento dell'elenco", e))
            }
        }
    }

    /** Con il testo vuoto torna l'elenco completo. */
    fun search(text: String) {
        prefix = text.trim()
        AppLog.i("List", if (prefix.isEmpty()) "ricerca azzerata" else "ricerca per prefisso \"$prefix\"")
        load()
    }

    /** Restituisce false se i dati non sono completi. */
    fun add(name: String, location: String): Boolean {
        if (name.isBlank() || location.isBlank()) {
            AppLog.d("List", "aggiunta rifiutata: servono nome e citta'")
            _message.value = "Servono nome e citta'"
            return false
        }
        viewModelScope.launch {
            _message.value = try {
                val created = api.addRestaurant(name.trim(), location.trim())
                AppLog.i("List", "creato ${created.name} (id ${created.id})")
                load()
                "Creato ${created.name} (id ${created.id})"
            } catch (e: Exception) {
                reportError("List", "aggiunta di \"${name.trim()}\"", e)
            }
        }
        return true
    }
}
