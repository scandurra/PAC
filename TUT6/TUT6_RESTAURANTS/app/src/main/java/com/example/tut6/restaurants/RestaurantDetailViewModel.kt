package com.example.tut6.restaurants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val restaurant: Restaurant? = null,
    val menu: Menu? = null,
    /** Piatti scelti per un menu non ancora creato. */
    val draft: List<Piatto> = emptyList(),
    val loading: Boolean = false,
    val message: String? = null,
    val deleted: Boolean = false
)

class RestaurantDetailViewModel(
    private val id: Long,
    // Una funzione e non l'API stessa: l'indirizzo del server puo' cambiare nelle Impostazioni
    private val apiProvider: () -> RestaurantApi = { Network.api }
) : ViewModel() {

    private val api get() = apiProvider()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun load() = request("caricamento") {
        _uiState.update { it.copy(restaurant = null, menu = null) }
        val restaurant = api.getRestaurant(id)
        _uiState.update { it.copy(restaurant = restaurant) }
        readMenu()
    }

    /**
     * Se il menu esiste il piatto va subito al server, altrimenti finisce nella bozza.
     * Restituisce false se i dati non sono validi.
     */
    fun addDish(name: String, price: String): Boolean {
        if (_uiState.value.loading) return false
        val piatto = parsePiatto(name, price)
        if (piatto == null) {
            AppLog.d("Detail", "piatto rifiutato: nome \"$name\", prezzo \"$price\"")
            _uiState.update { it.copy(message = "Nome (senza virgole) e prezzo non validi") }
            return false
        }
        if (_uiState.value.menu == null) {
            AppLog.d("Detail", "piatto \"${piatto.nome}\" aggiunto alla bozza del menu")
            _uiState.update { it.copy(draft = it.draft + piatto, message = null) }
        } else {
            request("aggiunta del piatto") {
                api.addDish(id, piatto.nome, piatto.prezzo).bodyOrNull()
                readMenu()
            }
        }
        return true
    }

    fun createMenu() {
        val draft = _uiState.value.draft
        if (draft.isEmpty()) return
        request("creazione del menu") {
            api.createMenu(id, draft.map { it.nome }, draft.map { it.prezzo }).bodyOrNull()
            _uiState.update { it.copy(draft = emptyList()) }
            // Si rilegge il menu: la risposta di addmenu non sempre e' quella salvata
            readMenu()
        }
    }

    fun delete() = request("cancellazione") {
        api.deleteRestaurant(id).bodyOrNull()
        _uiState.update { it.copy(deleted = true) }
    }

    /** La schermata ha reagito alla cancellazione: si riparte da zero. */
    fun deletionHandled() {
        _uiState.value = DetailUiState()
    }

    private suspend fun readMenu() {
        val menu = api.getMenuByRestaurantId(id).bodyOrNull()
        _uiState.update { it.copy(menu = menu) }
    }

    /** Una richiesta alla volta, con indicatore di caricamento ed errori. */
    private fun request(action: String, block: suspend () -> Unit) {
        if (_uiState.value.loading) {
            AppLog.d("Detail", "ristorante $id: $action ignorata, c'e' gia' una richiesta in corso")
            return
        }
        _uiState.update { it.copy(loading = true, message = null) }
        viewModelScope.launch {
            try {
                block()
                AppLog.i("Detail", "ristorante $id: $action riuscita")
            } catch (e: Exception) {
                _uiState.update { it.copy(message = reportError("Detail", "ristorante $id: $action", e)) }
            } finally {
                _uiState.update { it.copy(loading = false) }
            }
        }
    }
}
