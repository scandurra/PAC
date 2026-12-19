package com.example.tut6.tut6.android

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.tut6.tut6.android.ui.theme.TUT6_AndroidTheme

// Gli esempi delle slide, nello stesso ordine. Si vedono nel pannello Preview di Android Studio;
// Counter, CounterScreen e OpenMapButton compaiono anche nella prima schermata dell'app.

/** Slide "Kotlin essenziale": una data class (parente dei record Java). */
data class Restaurant(
    val id: Long,
    val name: String,
    val location: String
)

private val sampleRestaurants = listOf(
    Restaurant(0, "Hostaria dell'Orso", "Roma"),
    Restaurant(1, "Baffetto", "Roma"),
    Restaurant(3, "Seta", "Milano"),
    Restaurant(4, "L'Anonimo", "Dalmine")
)

/** Slide "Composable e anteprima". */
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Ciao $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Greeting("PAC")
}

/** Slide "Layout e Modifier": Column in verticale, Row in orizzontale. */
@Composable
fun RestaurantCard(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(16.dp)) {
        Text("Seta", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Milano")
            Text("4.5")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RestaurantCardPreview() {
    TUT6_AndroidTheme { RestaurantCard() }
}

/** Slide "Stato": con remember il valore resta tra una ricomposizione e l'altra. */
@Composable
fun Counter() {
    var count by remember { mutableIntStateOf(0) }
    Button(onClick = { count++ }) {
        Text("Premuto $count volte")
    }
}

/** Slide "State hoisting": lo stato scende, gli eventi salgono. */
@Composable
fun CounterScreen() {
    var count by rememberSaveable { mutableIntStateOf(0) }
    CounterButton(count = count, onIncrement = { count++ })
}

@Composable
fun CounterButton(count: Int, onIncrement: () -> Unit) {
    Button(onClick = onIncrement) { Text("Premuto $count volte") }
}

@Preview(showBackground = true)
@Composable
fun CounterButtonPreview() {
    TUT6_AndroidTheme { CounterButton(count = 7, onIncrement = {}) }
}

/** Slide "Liste": LazyColumn compone solo gli elementi visibili. */
@Composable
fun RestaurantNames(restaurants: List<Restaurant>, modifier: Modifier = Modifier) {
    LazyColumn(modifier) {
        items(restaurants, key = { it.id }) { r ->
            ListItem(
                headlineContent = { Text(r.name) },
                supportingContent = { Text(r.location) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RestaurantNamesPreview() {
    TUT6_AndroidTheme { RestaurantNames(sampleRestaurants) }
}

/**
 * Slide "Intent": un intent implicito, il sistema sceglie l'app che lo gestisce.
 * Il try/catch sulla slide non c'e' per brevita': senza, l'app si chiude se nessuna app
 * sa gestire l'intent (succede sugli emulatori senza Google Maps).
 */
@Composable
fun OpenMapButton() {
    val context = LocalContext.current
    Button(onClick = {
        val intent = Intent(Intent.ACTION_VIEW, "geo:0,0?q=Bergamo".toUri())
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Nessuna app per le mappe", Toast.LENGTH_SHORT).show()
        }
    }) { Text("Apri la mappa") }
}
