package com.example.tut6.restaurants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Response

data class MenuSearchUiState(
    val menu: Menu? = null,
    val loading: Boolean = false,
    val message: String? = null
)

class MenuSearchViewModel(
    // Una funzione e non l'API stessa: l'indirizzo del server puo' cambiare nelle Impostazioni
    private val apiProvider: () -> RestaurantApi = { Network.api }
) : ViewModel() {

    private val api get() = apiProvider()

    private val _uiState = MutableStateFlow(MenuSearchUiState())
    val uiState: StateFlow<MenuSearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    /** Il nome deve essere quello esatto del ristorante. */
    fun searchByName(name: String) {
        if (name.isNotBlank()) {
            search("ricerca del menu di \"${name.trim()}\"") { api.getMenuByRestaurantName(name.trim()) }
        }
    }

    fun searchById(text: String) {
        val menuId = text.trim().toLongOrNull()
        if (menuId == null) {
            AppLog.d("MenuSearch", "id del menu non valido: \"$text\"")
            searchJob?.cancel()
            _uiState.value = MenuSearchUiState(message = "L'id del menu e' un numero")
        } else {
            search("ricerca del menu $menuId") { api.getMenuById(menuId) }
        }
    }

    private fun search(action: String, call: suspend () -> Response<Menu>) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = MenuSearchUiState(loading = true)
            _uiState.value = try {
                val menu = call().bodyOrNull()
                AppLog.i(
                    "MenuSearch",
                    if (menu == null) "$action: nessun menu"
                    else "$action: trovato il menu ${menu.id} con ${menu.piatti.size} piatti"
                )
                MenuSearchUiState(
                    menu = menu,
                    message = if (menu == null) "Nessun menu trovato" else null
                )
            } catch (e: Exception) {
                MenuSearchUiState(message = reportError("MenuSearch", action, e))
            }
        }
    }
}
