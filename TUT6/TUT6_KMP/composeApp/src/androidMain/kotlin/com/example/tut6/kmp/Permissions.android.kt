package com.example.tut6.kmp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CompletableDeferred

@Composable
actual fun rememberPermissionsController(): PermissionsController {
    val context = LocalContext.current
    val controller = remember(context) { AndroidPermissionsController(context) }
    // Il risultato della richiesta di sistema torna qui e sblocca la funzione suspend request()
    controller.launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { controller.onResult() }
    return controller
}

class AndroidPermissionsController(private val context: Context) : PermissionsController {

    var launcher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>>? = null
    private var pending: CompletableDeferred<Unit>? = null

    fun onResult() {
        AppLog.d("Permissions", "la richiesta di sistema si e' chiusa")
        pending?.complete(Unit)
        pending = null
    }

    override suspend fun status(permission: AppPermission): PermissionStatus =
        if (isGranted(permission)) PermissionStatus.GRANTED else PermissionStatus.DENIED

    override suspend fun request(permission: AppPermission): PermissionStatus {
        val names = manifestPermissions(permission)
        val launcher = launcher
        if (!isGranted(permission) && names.isNotEmpty() && launcher != null) {
            val answer = CompletableDeferred<Unit>()
            pending = answer
            AppLog.d("Permissions", "richiesta di sistema (API ${Build.VERSION.SDK_INT}): ${names.joinToString()}")
            launcher.launch(names)
            answer.await()
        }
        return status(permission)
    }

    override fun openSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /*
     * I permessi di Android che corrispondono a ognuno dei nostri:
     *  - BLE: da Android 12 SCAN e CONNECT; prima la scansione richiede la posizione
     *  - notifiche: permesso a runtime solo da Android 13
     *  - posizione: approssimativa e precisa si chiedono insieme
     */
    private fun manifestPermissions(permission: AppPermission): Array<String> = when (permission) {
        AppPermission.BLUETOOTH ->
            if (Build.VERSION.SDK_INT >= 31) {
                arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        AppPermission.NOTIFICATIONS ->
            if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.POST_NOTIFICATIONS)
            else emptyArray()
        AppPermission.LOCATION ->
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun isGranted(permission: AppPermission): Boolean {
        val names = manifestPermissions(permission)
        if (names.isEmpty()) return true
        // Posizione: basta quella approssimativa (dall'Android 12 l'utente puo' scegliere solo quella)
        return if (permission == AppPermission.LOCATION) names.any { granted(it) } else names.all { granted(it) }
    }

    private fun granted(name: String) =
        context.checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED
}
