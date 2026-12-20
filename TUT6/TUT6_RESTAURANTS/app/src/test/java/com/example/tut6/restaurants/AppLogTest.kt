package com.example.tut6.restaurants

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Il sistema di log sulla JVM, senza emulatore: un LogSink che raccoglie i messaggi in una lista
 * al posto di Logcat.
 */
class AppLogTest {

    private class Entry(
        val level: LogLevel,
        val tag: String,
        val message: String,
        val error: Throwable?
    )

    private val entries = mutableListOf<Entry>()

    @Before
    fun collectMessages() {
        AppLog.minLevel = LogLevel.DEBUG
        AppLog.sink = LogSink { level, tag, message, error ->
            entries += Entry(level, tag, message, error)
        }
    }

    @After
    fun restore() {
        AppLog.sink = LogcatSink
        AppLog.minLevel = LogLevel.DEBUG
        ServerSettings.save(DEFAULT_BASE_URL)
    }

    /** Un client che usa il LoggingInterceptor e poi risponde come dice [answer]. */
    private fun clientAnswering(answer: (Request) -> okhttp3.Response) = OkHttpClient.Builder()
        .addInterceptor(LoggingInterceptor())
        .addInterceptor { chain -> answer(chain.request()) }
        .build()

    private val request = Request.Builder().url("http://10.0.2.2:8085/api/v1/restaurants").build()

    @Test
    fun theTagHasTheAppPrefixAndTheComponent() {
        AppLog.i("Network", "ciao")

        val entry = entries.single()
        assertEquals("Restaurants.Network", entry.tag)
        assertEquals(LogLevel.INFO, entry.level)
        assertEquals("ciao", entry.message)
    }

    @Test
    fun messagesBelowTheMinimumLevelAreDropped() {
        AppLog.minLevel = LogLevel.INFO

        AppLog.d("App", "dettaglio")
        AppLog.i("App", "evento")
        AppLog.w("App", "problema")

        assertEquals(listOf(LogLevel.INFO, LogLevel.WARN), entries.map { it.level })
    }

    @Test
    fun theInterceptorLogsRequestAndSuccessfulResponse() {
        val client = clientAnswering { req ->
            okhttp3.Response.Builder().request(req).protocol(Protocol.HTTP_1_1).code(200)
                .message("test").body("[]".toResponseBody("application/json".toMediaType())).build()
        }

        client.newCall(request).execute().close()

        assertEquals(listOf(LogLevel.DEBUG, LogLevel.INFO), entries.map { it.level })
        assertEquals("-> GET http://10.0.2.2:8085/api/v1/restaurants", entries[0].message)
        assertTrue(entries[1].message.startsWith("<- 200 GET http://10.0.2.2:8085/api/v1/restaurants ("))
    }

    @Test
    fun anHttpErrorIsAWarning() {
        val client = clientAnswering { req ->
            okhttp3.Response.Builder().request(req).protocol(Protocol.HTTP_1_1).code(404)
                .message("Not Found").body("".toResponseBody("application/json".toMediaType())).build()
        }

        client.newCall(request).execute().close()

        assertEquals(LogLevel.WARN, entries.last().level)
        assertTrue(entries.last().message.startsWith("<- 404 GET"))
    }

    @Test
    fun aFailedConnectionIsLoggedWithItsCauseAndStillThrown() {
        val client = clientAnswering { throw IOException("Failed to connect to /10.0.2.2:8085") }

        assertThrows(IOException::class.java) { client.newCall(request).execute() }

        val last = entries.last()
        assertEquals(LogLevel.ERROR, last.level)
        assertTrue(last.message.contains("GET http://10.0.2.2:8085/api/v1/restaurants"))
        assertTrue(last.message.contains("IOException: Failed to connect to /10.0.2.2:8085"))
    }

    @Test
    fun changingTheServerAddressIsLogged() {
        assertTrue(ServerSettings.save("http://192.168.1.20:9000/demo"))
        assertFalse(ServerSettings.save("senza http"))

        val info = entries.first { it.tag == "Restaurants.Settings" && it.level == LogLevel.INFO }
        assertTrue(info.message.endsWith("-> http://192.168.1.20:9000/demo/"))
        assertEquals(LogLevel.WARN, entries.last().level)
        assertTrue(entries.last().message.contains("senza http"))
    }

    @Test
    fun reportErrorLogsAndReturnsTheMessageForTheUser() {
        val noServer = IOException("timeout")
        assertEquals("Server non raggiungibile", reportError("List", "caricamento", noServer))
        assertEquals(LogLevel.WARN, entries.last().level)
        assertEquals("Restaurants.List", entries.last().tag)

        // Un errore inatteso e' ERROR e porta con se' l'eccezione (stack trace)
        val bad = SerializationException("campo mancante")
        assertEquals("Risposta non valida", reportError("List", "caricamento", bad))
        assertEquals(LogLevel.ERROR, entries.last().level)
        assertSame(bad, entries.last().error)
    }

    @Test
    fun aCancelledRequestIsNotAnError() {
        val before = entries.size

        assertThrows(CancellationException::class.java) {
            reportError("List", "caricamento", CancellationException("annullata"))
        }

        assertEquals(before, entries.size)
    }
}
