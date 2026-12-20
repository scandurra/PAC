package com.example.tut6.kmp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = {
            AppLog.i("Desktop", "finestra chiusa")
            exitApplication()
        },
        title = "TUT6_KMP",
    ) {
        App()
    }
}