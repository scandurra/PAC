package com.example.tut6.restaurants

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

/**
 * Mostra il contenuto solo se l'app puo' usare la rete locale (il PC con Spring e' sulla rete
 * locale dell'emulatore). Da Android 17 (API 37) il permesso va chiesto a runtime.
 * Finche' non e' concesso non si raggiunge nessuna schermata, Impostazioni comprese.
 */
@Composable
fun LocalNetworkGate(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 37 ||
                context.checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { result -> granted = result }

    if (granted) {
        content()
    } else {
        Centered(modifier) {
            Text("Per contattare il server serve l'accesso alla rete locale")
            Button(onClick = {
                launcher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
            }) {
                Text("Consenti rete locale")
            }
        }
    }
}
