package com.example.tut6.restaurants

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun RestaurantListScreen(
    state: RestaurantsUiState,
    message: String?,
    serverUrl: String,
    onSearch: (String) -> Unit,
    onAdd: (String, String) -> Boolean,
    onRetry: () -> Unit,
    onSelect: (Long) -> Unit,
    onMenuSearch: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var prefix by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }

    LazyColumn(modifier.fillMaxSize()) {
        item {
            Section {
                // Si vede subito a quale server sta parlando l'app
                Text("Server: $serverUrl", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onSettings) { Text("Impostazioni") }
                Field(prefix, { prefix = it }, "Nome che inizia per (maiuscole comprese)")
                Button(onClick = { onSearch(prefix) }) { Text("Cerca") }
                TextButton(onClick = onMenuSearch) { Text("Cerca un menu") }
            }
        }
        item {
            Section {
                Text("Nuovo ristorante", style = MaterialTheme.typography.titleMedium)
                Field(name, { name = it }, "Nome")
                Field(location, { location = it }, "Citta'")
                Button(onClick = {
                    if (onAdd(name, location)) {
                        name = ""
                        location = ""
                    }
                }) { Text("Aggiungi") }
                message?.let { Text(it) }
            }
            HorizontalDivider()
        }
        when (state) {
            RestaurantsUiState.Loading -> item {
                Section { CircularProgressIndicator() }
            }
            is RestaurantsUiState.Error -> item {
                Section {
                    Text(state.message)
                    Button(onClick = onRetry) { Text("Riprova") }
                }
            }
            is RestaurantsUiState.Success -> {
                if (state.restaurants.isEmpty()) {
                    item { Section { Text("Nessun ristorante") } }
                }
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
}

@Composable
fun RestaurantDetailScreen(
    state: DetailUiState,
    onRetry: () -> Unit,
    onAddDish: (String, String) -> Boolean,
    onCreateMenu: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    val restaurant = state.restaurant
    if (restaurant == null) {
        Centered(modifier) {
            if (state.loading) {
                CircularProgressIndicator()
            } else {
                Text(state.message ?: "Ristorante non trovato")
                Button(onClick = onRetry) { Text("Riprova") }
            }
        }
        return
    }

    LazyColumn(modifier.fillMaxSize()) {
        item {
            Section {
                Text(restaurant.name, style = MaterialTheme.typography.headlineMedium)
                Text("${restaurant.location} - id ${restaurant.id}")
                if (state.loading) CircularProgressIndicator()
                state.message?.let { Text(it) }
            }
            HorizontalDivider()
        }
        val menu = state.menu
        if (menu != null) {
            dishes("Menu (id ${menu.id})", menu.piatti)
        } else {
            dishes("Nessun menu: prepara i piatti", state.draft)
        }
        item {
            Section {
                Field(name, { name = it }, "Piatto")
                Field(price, { price = it }, "Prezzo", KeyboardType.Decimal)
                Button(
                    enabled = !state.loading,
                    onClick = {
                        if (onAddDish(name, price)) {
                            name = ""
                            price = ""
                        }
                    }
                ) { Text(if (menu != null) "Aggiungi piatto" else "Aggiungi alla bozza") }
                if (menu == null) {
                    Button(
                        enabled = !state.loading && state.draft.isNotEmpty(),
                        onClick = onCreateMenu
                    ) { Text("Crea menu") }
                }
                OutlinedButton(
                    enabled = !state.loading,
                    onClick = { confirmDelete = true }
                ) { Text("Elimina ristorante") }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Eliminare ${restaurant.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text("Elimina") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Annulla") }
            }
        )
    }
}

@Composable
fun MenuSearchScreen(
    state: MenuSearchUiState,
    onSearchByName: (String) -> Unit,
    onSearchById: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var menuId by rememberSaveable { mutableStateOf("") }

    LazyColumn(modifier.fillMaxSize()) {
        item {
            Section {
                Field(name, { name = it }, "Nome esatto del ristorante")
                Button(onClick = { onSearchByName(name) }) { Text("Cerca per nome") }
                Field(menuId, { menuId = it }, "Id del menu", KeyboardType.Number)
                Button(onClick = { onSearchById(menuId) }) { Text("Cerca per id") }
                if (state.loading) CircularProgressIndicator()
                state.message?.let { Text(it) }
            }
            HorizontalDivider()
        }
        state.menu?.let { menu ->
            dishes("${menu.restaurant.name} (menu ${menu.id})", menu.piatti)
        }
    }
}

/**
 * Impostazioni: l'indirizzo base delle API. Si salva solo se e' un indirizzo http o https
 * valido; onSave dice se e' stato accettato.
 */
@Composable
fun SettingsScreen(
    currentUrl: String,
    onSave: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var url by rememberSaveable { mutableStateOf(currentUrl) }
    var invalid by rememberSaveable { mutableStateOf(false) }

    LazyColumn(modifier.fillMaxSize()) {
        item {
            Section {
                Text("Indirizzo del server", style = MaterialTheme.typography.titleMedium)
                Field(
                    value = url,
                    onValueChange = {
                        url = it
                        invalid = false
                    },
                    label = "Indirizzo base delle API",
                    keyboardType = KeyboardType.Uri
                )
                if (invalid) {
                    Text(
                        "Indirizzo non valido: ci vuole http:// o https://, ad esempio $DEFAULT_BASE_URL",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(onClick = { invalid = !onSave(url) }) { Text("Salva") }
                OutlinedButton(onClick = {
                    url = DEFAULT_BASE_URL
                    invalid = false
                }) { Text("Ripristina il predefinito") }
            }
            HorizontalDivider()
        }
        item {
            Section {
                Text("Quale indirizzo usare", style = MaterialTheme.typography.titleMedium)
                Text("Emulatore (10.0.2.2 e' il PC): $DEFAULT_BASE_URL")
                Text(
                    "Telefono con cavo USB, dopo \"adb reverse tcp:8085 tcp:8085\": " +
                        "http://localhost:8085/api/v1/"
                )
                Text("Telefono sulla stessa rete Wi-Fi del PC: http://IP-DEL-PC:8085/api/v1/")
                Text("Porta e percorso sono quelli del server: l'indirizzo finisce dove iniziano restaurants e menus.")
            }
        }
    }
}

/** Titolo ed elenco dei piatti dentro una LazyColumn. */
private fun LazyListScope.dishes(title: String, piatti: List<Piatto>) {
    item {
        Section { Text(title, style = MaterialTheme.typography.titleMedium) }
    }
    items(piatti) { p ->
        ListItem(
            headlineContent = { Text(p.nome) },
            trailingContent = { Text("%.2f EUR".format(p.prezzo)) }
        )
    }
}

@Composable
private fun Section(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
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
