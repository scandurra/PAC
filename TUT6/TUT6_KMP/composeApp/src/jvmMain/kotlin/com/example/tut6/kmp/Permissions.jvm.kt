package com.example.tut6.kmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/** Sul desktop non ci sono permessi da chiedere: e' tutto concesso. */
@Composable
actual fun rememberPermissionsController(): PermissionsController = remember { DesktopPermissionsController() }

class DesktopPermissionsController : PermissionsController {
    override suspend fun status(permission: AppPermission) = PermissionStatus.GRANTED
    override suspend fun request(permission: AppPermission) = PermissionStatus.GRANTED
    override fun openSettings() = Unit
}
