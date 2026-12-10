package com.example.tut6.tut6.android

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tut6.tut6.android.ui.theme.TUT6_AndroidTheme

/** Prima schermata: l'Esercizio 1 e, sotto, alcuni esempi delle slide. */
@Composable
fun HomeScreen(onShowCount: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Esercizio 1 - Contatore", style = MaterialTheme.typography.titleLarge)
        CounterRoute(onShowCount = onShowCount)

        HorizontalDivider()
        Text("Punto 3 - Ruotate lo schermo", style = MaterialTheme.typography.titleMedium)
        RotationExperiment()

        HorizontalDivider()
        Text("Esempi delle slide", style = MaterialTheme.typography.titleMedium)
        Counter()        // slide "Stato"
        CounterScreen()  // slide "State hoisting"
        OpenMapButton()  // slide "Intent"
    }
}

/**
 * Punto 4: collega ViewModel e UI (slide "Collegare ViewModel e UI").
 * viewModel() restituisce l'istanza esistente o ne crea una; collectAsStateWithLifecycle
 * osserva il flusso solo quando la UI e' visibile.
 */
@Composable
fun CounterRoute(
    onShowCount: (Int) -> Unit,
    viewModel: CounterViewModel = viewModel()
) {
    val count by viewModel.count.collectAsStateWithLifecycle()
    CounterContent(
        count = count,
        onIncrement = viewModel::increment,
        onReset = viewModel::reset,
        onShowCount = { onShowCount(count) }
    )
}

/**
 * Punti 1 e 2: composable senza stato (state hoisting). Riceve il valore e segnala gli eventi;
 * per questo si puo' vedere in anteprima e riusare.
 */
@Composable
fun CounterContent(
    count: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onShowCount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Valore: $count", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onIncrement) { Text("+1") }
            OutlinedButton(onClick = onReset) { Text("Azzera") }
        }
        // Punto 5: apre la seconda schermata con il valore raggiunto.
        TextButton(onClick = onShowCount) { Text("Mostra il valore raggiunto") }
    }
}

/**
 * Punto 3: premete entrambi i pulsanti, poi ruotate lo schermo. Il valore conservato con
 * remember torna a 0 (l'Activity viene ricreata); quello con rememberSaveable resta.
 * Il contatore del ViewModel, sopra, resta anche lui.
 */
@Composable
fun RotationExperiment(modifier: Modifier = Modifier) {
    var withRemember by remember { mutableIntStateOf(0) }
    var withSaveable by rememberSaveable { mutableIntStateOf(0) }

    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { withRemember++ }) { Text("remember: $withRemember") }
        Button(onClick = { withSaveable++ }) { Text("rememberSaveable: $withSaveable") }
    }
}

/** Punto 5: la seconda schermata riceve il valore come argomento della chiave Detail. */
@Composable
fun DetailScreen(count: Int, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Valore raggiunto", style = MaterialTheme.typography.titleLarge)
        Text("$count", style = MaterialTheme.typography.displayLarge)
        Button(onClick = onBack) { Text("Indietro") }
    }
}

@Preview(showBackground = true)
@Composable
fun CounterContentPreview() {
    TUT6_AndroidTheme {
        CounterContent(count = 3, onIncrement = {}, onReset = {}, onShowCount = {})
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    TUT6_AndroidTheme {
        DetailScreen(count = 42, onBack = {})
    }
}
