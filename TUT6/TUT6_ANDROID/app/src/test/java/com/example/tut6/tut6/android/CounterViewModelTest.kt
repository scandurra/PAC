package com.example.tut6.tut6.android

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Il ViewModel non dipende dalla UI, quindi si prova con un normale test JUnit sulla JVM,
 * senza emulatore.
 */
class CounterViewModelTest {

    @Test
    fun incrementAndReset() {
        val viewModel = CounterViewModel()

        viewModel.increment()
        viewModel.increment()
        assertEquals(2, viewModel.count.value)

        viewModel.reset()
        assertEquals(0, viewModel.count.value)
    }
}
