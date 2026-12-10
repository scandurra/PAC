package com.example.tut6.restaurants

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable
data object RestaurantList : NavKey

@Serializable
data class RestaurantDetail(val id: Long) : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    LocalNetworkGate(modifier) {
                        RestaurantApp(modifier)
                    }
                }
            }
        }
    }
}

@Composable
fun RestaurantApp(
    modifier: Modifier = Modifier,
    viewModel: RestaurantsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(RestaurantList)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<RestaurantList> {
                RestaurantListScreen(
                    state = state,
                    onRetry = viewModel::load,
                    onSelect = { id -> backStack.add(RestaurantDetail(id)) },
                    modifier = modifier
                )
            }
            entry<RestaurantDetail> { key ->
                val success = state as? RestaurantsUiState.Success
                RestaurantDetailScreen(
                    restaurant = success?.restaurants?.find { it.id == key.id },
                    modifier = modifier
                )
            }
        }
    )
}
