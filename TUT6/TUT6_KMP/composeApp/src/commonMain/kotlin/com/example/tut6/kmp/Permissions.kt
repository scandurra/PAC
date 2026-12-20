package com.example.tut6.kmp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/*
 * Permessi in Kotlin Multiplatform. Il codice comune dichiara COSA serve (expect), ogni piattaforma
 * lo realizza con le proprie API (actual):
 *  - Android: ActivityResultContracts (androidMain/Permissions.android.kt)
 *  - iOS: CoreBluetooth, CoreLocation, UserNotifications (iosMain/Permissions.ios.kt)
 *  - Desktop: nessun permesso da chiedere (jvmMain/Permissions.jvm.kt)
 */

enum class AppPermission(val label: String) {
    BLUETOOTH("Bluetooth (BLE)"),
    NOTIFICATIONS("Notifiche"),
    LOCATION("Posizione")
}

enum class PermissionStatus { GRANTED, DENIED }

interface PermissionsController {
    /** Lo stato attuale, senza mostrare nessuna richiesta all'utente. */
    suspend fun status(permission: AppPermission): PermissionStatus

    /** Mostra la richiesta di sistema (se serve) e restituisce lo stato dopo la risposta. */
    suspend fun request(permission: AppPermission): PermissionStatus

    /** Apre le impostazioni dell'app: dopo un rifiuto e' l'unico modo per cambiare idea. */
    fun openSettings()
}

/** Ogni piattaforma costruisce il suo controller (su Android serve il launcher della Activity). */
@Composable
expect fun rememberPermissionsController(): PermissionsController

@Composable
fun PermissionsPanel(modifier: Modifier = Modifier) {
    val controller = rememberPermissionsController()
    val scope = rememberCoroutineScope()
    val statuses = remember { mutableStateMapOf<AppPermission, PermissionStatus>() }

    LaunchedEffect(controller) {
        AppPermission.entries.forEach {
            val status = controller.status(it)
            statuses[it] = status
            AppLog.i("Permissions", "stato iniziale: ${it.label} = $status")
        }
    }

    Column(modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Permessi", style = MaterialTheme.typography.titleMedium)
        AppPermission.entries.forEach { permission ->
            val status = statuses[permission]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(permission.label)
                    Text(
                        when (status) {
                            null -> "..."
                            PermissionStatus.GRANTED -> "Concesso"
                            PermissionStatus.DENIED -> "Non concesso"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Button(
                    onClick = {
                        scope.launch {
                            AppLog.i("Permissions", "richiesta: ${permission.label}")
                            val result = controller.request(permission)
                            statuses[permission] = result
                            AppLog.i("Permissions", "risposta: ${permission.label} = $result")
                        }
                    },
                    enabled = status != PermissionStatus.GRANTED
                ) { Text("Richiedi") }
            }
        }
        TextButton(onClick = {
            AppLog.i("Permissions", "apro le impostazioni dell'app")
            controller.openSettings()
        }) { Text("Impostazioni dell'app") }
    }
}
