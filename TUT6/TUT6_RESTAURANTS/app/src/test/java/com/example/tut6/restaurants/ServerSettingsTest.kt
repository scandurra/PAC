package com.example.tut6.restaurants

import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le Impostazioni sulla JVM, senza emulatore: il controllo dell'indirizzo e il fatto che l'API
 * segua l'indirizzo scelto.
 */
class ServerSettingsTest {

    // Gli altri test non devono trovare l'indirizzo cambiato
    @After
    fun restoreDefault() {
        ServerSettings.save(DEFAULT_BASE_URL)
    }

    @Test
    fun addsTheTrailingSlashAndIgnoresSpaces() {
        assertEquals(
            "http://10.0.2.2:8085/api/v1/",
            normalizeBaseUrl(" http://10.0.2.2:8085/api/v1 ")
        )
        assertEquals(
            "http://10.0.2.2:8085/api/v1/",
            normalizeBaseUrl("http://10.0.2.2:8085/api/v1/")
        )
    }

    @Test
    fun keepsSchemeHostPortAndPath() {
        assertEquals("https://example.com/", normalizeBaseUrl("https://example.com"))
        assertEquals("http://localhost:8080/", normalizeBaseUrl("http://localhost:8080"))
        assertEquals(
            "http://192.168.1.20:9000/demo/",
            normalizeBaseUrl("http://192.168.1.20:9000/demo")
        )
    }

    @Test
    fun rejectsWhatIsNotAnHttpAddress() {
        assertNull(normalizeBaseUrl(""))
        assertNull(normalizeBaseUrl("   "))
        assertNull(normalizeBaseUrl("10.0.2.2:8085"))               // manca http://
        assertNull(normalizeBaseUrl("localhost:8085"))              // manca http://
        assertNull(normalizeBaseUrl("ftp://10.0.2.2/"))             // solo http e https
        assertNull(normalizeBaseUrl("http://"))                     // manca l'host
        assertNull(normalizeBaseUrl("http://10.0.2.2:8085/api?x=1")) // niente query
        assertNull(normalizeBaseUrl("http://10.0.2.2:8085/api#top")) // niente frammento
    }

    @Test
    fun requestsGoToTheChosenAddress() = runBlocking {
        var requested = ""
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requested = chain.request().url.toString()
                okhttp3.Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("test")
                    .body("[]".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        Network.create(client, "http://192.168.1.20:9000/demo/").getRestaurants()

        assertEquals("http://192.168.1.20:9000/demo/restaurants", requested)
    }

    @Test
    fun theApiIsRebuiltOnlyWhenTheAddressChanges() {
        val first = Network.api
        assertSame(first, Network.api)

        assertTrue(ServerSettings.save("http://192.168.1.20:9000/demo"))
        val second = Network.api
        assertNotSame(first, second)
        assertEquals("http://192.168.1.20:9000/demo/", ServerSettings.url.value)

        // Un indirizzo non valido non cambia niente
        assertFalse(ServerSettings.save("senza http"))
        assertSame(second, Network.api)
    }
}
