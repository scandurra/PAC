package com.example.tut6.restaurants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** I tre stati possibili della schermata: caricamento, dati arrivati, errore. */
sealed interface RestaurantsUiState {
    data object Loading : RestaurantsUiState
    data class Success(val restaurants: List<Restaurant>) : RestaurantsUiState
    data class Error(val message: String) : RestaurantsUiState
}

class RestaurantsViewModel(
    private val api: RestaurantApi = Network.api
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<RestaurantsUiState>(RestaurantsUiState.Loading)
    val uiState: StateFlow<RestaurantsUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = RestaurantsUiState.Loading
            _uiState.value = try {
                RestaurantsUiState.Success(api.getRestaurants())
            } catch (e: IOException) {
                RestaurantsUiState.Error("Server non raggiungibile")
            } catch (e: HttpException) {
                RestaurantsUiState.Error("Errore HTTP ${e.code()}")
            } catch (e: SerializationException) {
                RestaurantsUiState.Error("Risposta non valida")
            }
        }
    }
}
