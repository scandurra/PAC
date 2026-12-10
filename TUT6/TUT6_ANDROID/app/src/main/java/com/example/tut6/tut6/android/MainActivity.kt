package com.example.tut6.tut6.android

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.tut6.tut6.android.ui.theme.TUT6_AndroidTheme
import kotlinx.serialization.Serializable

// Chiavi delle schermate per Navigation 3: oggetti tipizzati, non stringhe.
// Un argomento sbagliato (ad esempio una String al posto di un Int) e' un errore di compilazione.
@Serializable
data object Home : NavKey

@Serializable
data class Detail(val count: Int) : NavKey

/** Tag per Logcat: filtrate con "Lifecycle" per vedere l'ordine delle chiamate. */
private const val TAG = "Lifecycle"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        enableEdgeToEdge()
        setContent {
            TUT6_AndroidTheme {
                Scaffold { innerPadding ->
                    App(Modifier.padding(innerPadding))
                }
            }
        }
    }

    // Ciclo di vita (slide "Ciclo di vita di una Activity"). Provate:
    // avvio, tasto Home, ritorno nell'app e rotazione dello schermo.
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }
}

/**
 * Navigation 3: il back stack e' una lista di chiavi. Per avanzare si aggiunge una chiave,
 * per tornare indietro si toglie l'ultima.
 */
@Composable
fun App(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(Home)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Home> {
                HomeScreen(
                    onShowCount = { count -> backStack.add(Detail(count)) },
                    modifier = modifier
                )
            }
            entry<Detail> { key ->
                DetailScreen(
                    count = key.count,
                    onBack = { backStack.removeLastOrNull() },
                    modifier = modifier
                )
            }
        }
    )
}
