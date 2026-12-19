package com.example.tut6.kmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBCentralManagerDelegateProtocol
import platform.CoreBluetooth.CBManager
import platform.CoreBluetooth.CBManagerAuthorizationAllowedAlways
import platform.CoreBluetooth.CBManagerAuthorizationNotDetermined
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.NSObject

/*
 * Su iOS i permessi si chiedono con le API di sistema, chiamate direttamente da Kotlin.
 * In iosApp/iosApp/Info.plist servono i testi mostrati nella richiesta:
 * NSBluetoothAlwaysUsageDescription e NSLocationWhenInUseUsageDescription.
 * Su iOS la richiesta compare una sola volta: dopo un rifiuto si va nelle Impostazioni.
 */

@Composable
actual fun rememberPermissionsController(): PermissionsController = remember { IosPermissionsController() }

private class LocationDelegate : NSObject(), CLLocationManagerDelegateProtocol {
    var onChange: (() -> Unit)? = null
    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        onChange?.invoke()
    }
}

private class BluetoothDelegate : NSObject(), CBCentralManagerDelegateProtocol {
    var onChange: (() -> Unit)? = null
    override fun centralManagerDidUpdateState(central: CBCentralManager) {
        onChange?.invoke()
    }
}

class IosPermissionsController : PermissionsController {

    // I delegate sono "weak" in iOS: vanno tenuti vivi da qui
    private val locationDelegate = LocationDelegate()
    private val locationManager = CLLocationManager().also { it.delegate = locationDelegate }
    private val bluetoothDelegate = BluetoothDelegate()
    private var centralManager: CBCentralManager? = null

    override suspend fun status(permission: AppPermission): PermissionStatus {
        val granted = when (permission) {
            AppPermission.BLUETOOTH -> bluetoothGranted()
            AppPermission.NOTIFICATIONS -> notificationsGranted()
            AppPermission.LOCATION -> locationGranted()
        }
        return if (granted) PermissionStatus.GRANTED else PermissionStatus.DENIED
    }

    override suspend fun request(permission: AppPermission): PermissionStatus {
        when (permission) {
            AppPermission.BLUETOOTH -> requestBluetooth()
            AppPermission.NOTIFICATIONS -> requestNotifications()
            AppPermission.LOCATION -> requestLocation()
        }
        return status(permission)
    }

    override fun openSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any>(), null)
    }

    // ---------- Posizione (solo mentre l'app e' in uso)

    private fun locationGranted(): Boolean {
        val s = locationManager.authorizationStatus
        return s == kCLAuthorizationStatusAuthorizedWhenInUse || s == kCLAuthorizationStatusAuthorizedAlways
    }

    private suspend fun requestLocation() {
        if (locationManager.authorizationStatus != kCLAuthorizationStatusNotDetermined) return
        suspendCancellableCoroutine<Unit> { cont ->
            locationDelegate.onChange = {
                if (locationManager.authorizationStatus != kCLAuthorizationStatusNotDetermined) {
                    locationDelegate.onChange = null
                    cont.resume(Unit)
                }
            }
            locationManager.requestWhenInUseAuthorization()
        }
    }

    // ---------- Bluetooth: la richiesta compare quando si crea il CBCentralManager

    private fun bluetoothGranted(): Boolean = CBManager.authorization == CBManagerAuthorizationAllowedAlways

    private suspend fun requestBluetooth() {
        if (CBManager.authorization != CBManagerAuthorizationNotDetermined) return
        suspendCancellableCoroutine<Unit> { cont ->
            bluetoothDelegate.onChange = {
                if (CBManager.authorization != CBManagerAuthorizationNotDetermined) {
                    bluetoothDelegate.onChange = null
                    cont.resume(Unit)
                }
            }
            centralManager = CBCentralManager(delegate = bluetoothDelegate, queue = null)
        }
    }

    // ---------- Notifiche

    private suspend fun notificationsGranted(): Boolean = suspendCancellableCoroutine<Boolean> { cont ->
        UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
            val s = settings?.authorizationStatus
            cont.resume(s == UNAuthorizationStatusAuthorized || s == UNAuthorizationStatusProvisional)
        }
    }

    private suspend fun requestNotifications() {
        suspendCancellableCoroutine<Unit> { cont ->
            UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
                UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
            ) { _, _ -> cont.resume(Unit) }
        }
    }
}
