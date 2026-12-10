package com.example.tut6.restaurants

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RestaurantListScreen(
    state: RestaurantsUiState,
    onRetry: () -> Unit,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        RestaurantsUiState.Loading -> Centered(modifier) {
            CircularProgressIndicator()
        }
        is RestaurantsUiState.Error -> Centered(modifier) {
            Text(state.message)
            Button(onClick = onRetry) { Text("Riprova") }
        }
        is RestaurantsUiState.Success -> LazyColumn(modifier.fillMaxSize()) {
            items(state.restaurants, key = { it.id }) { r ->
                ListItem(
                    headlineContent = { Text(r.name) },
                    supportingContent = { Text(r.location) },
                    modifier = Modifier.clickable { onSelect(r.id) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun RestaurantDetailScreen(
    restaurant: Restaurant?,
    modifier: Modifier = Modifier
) {
    Centered(modifier) {
        if (restaurant == null) {
            Text("Ristorante non trovato")
        } else {
            Text(restaurant.name, style = MaterialTheme.typography.headlineMedium)
            Text(restaurant.location)
        }
    }
}

@Composable
fun Centered(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
    }
}
