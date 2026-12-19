package com.example.tut6.restaurants

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

@Serializable
data object MenuSearch : NavKey

@Serializable
data object Settings : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // L'indirizzo del server va letto prima della prima richiesta di rete
        ServerSettings.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold { innerPadding ->
                    // imePadding: la tastiera non copre i campi in fondo alla schermata
                    val modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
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
    listViewModel: RestaurantsViewModel = viewModel()
) {
    val state by listViewModel.uiState.collectAsStateWithLifecycle()
    val message by listViewModel.message.collectAsStateWithLifecycle()
    val serverUrl by ServerSettings.url.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(RestaurantList)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<RestaurantList> {
                RestaurantListScreen(
                    state = state,
                    message = message,
                    serverUrl = serverUrl,
                    onSearch = listViewModel::search,
                    onAdd = listViewModel::add,
                    onRetry = listViewModel::load,
                    onSelect = { id -> backStack.add(RestaurantDetail(id)) },
                    onMenuSearch = { backStack.add(MenuSearch) },
                    onSettings = { backStack.add(Settings) },
                    modifier = modifier
                )
            }
            entry<RestaurantDetail> { key ->
                // Un ViewModel per ogni ristorante e per ogni server: cambiando indirizzo
                // non restano a video i dati del server di prima
                val detail = viewModel(key = "detail-$serverUrl-${key.id}") {
                    RestaurantDetailViewModel(key.id)
                }
                val detailState by detail.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(key.id) { detail.load() }
                LaunchedEffect(detailState.deleted) {
                    if (detailState.deleted) {
                        detail.deletionHandled()
                        listViewModel.load()
                        if (backStack.lastOrNull() == key) backStack.removeLastOrNull()
                    }
                }

                RestaurantDetailScreen(
                    state = detailState,
                    onRetry = detail::load,
                    onAddDish = detail::addDish,
                    onCreateMenu = detail::createMenu,
                    onDelete = { detail.delete() },
                    modifier = modifier
                )
            }
            entry<MenuSearch> {
                val search: MenuSearchViewModel = viewModel(key = "menus-$serverUrl")
                val searchState by search.uiState.collectAsStateWithLifecycle()
                MenuSearchScreen(
                    state = searchState,
                    onSearchByName = search::searchByName,
                    onSearchById = search::searchById,
                    modifier = modifier
                )
            }
            entry<Settings> {
                SettingsScreen(
                    currentUrl = serverUrl,
                    onSave = { text ->
                        val saved = ServerSettings.save(text)
                        if (saved) {
                            listViewModel.load()          // l'elenco si ricarica dal nuovo server
                            backStack.removeLastOrNull()  // e si torna indietro
                        }
                        saved
                    },
                    modifier = modifier
                )
            }
        }
    )
}
