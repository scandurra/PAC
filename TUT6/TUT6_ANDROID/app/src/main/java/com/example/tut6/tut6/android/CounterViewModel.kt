package com.example.tut6.tut6.android

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Esercizio 1, punto 4: lo stato del contatore sta nel ViewModel, che sopravvive alla rotazione.
 * La UI legge [count] e chiama [increment] e [reset]: non puo' cambiare il valore direttamente.
 */
class CounterViewModel : ViewModel() {

    private val _count = MutableStateFlow(0)          // modificabile, solo qui dentro
    val count: StateFlow<Int> = _count.asStateFlow()  // sola lettura, per la UI

    fun increment() {
        _count.update { it + 1 }
    }

    fun reset() {
        _count.value = 0
    }
}
