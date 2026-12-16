package com.example.tut6.restaurants

import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Verifica metodo e indirizzo di tutte le API senza un server: un interceptor di OkHttp
 * registra la richiesta e risponde con un corpo preparato.
 */
class RestaurantApiTest {

    private var lastRequest = ""
    private var code = 200
    private var reply = ""

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
            val query = request.url.encodedQuery?.let { "?$it" } ?: ""
            lastRequest = "${request.method} ${request.url.encodedPath}$query"
            okhttp3.Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("test")
                .body(reply.toResponseBody("application/json".toMediaType()))
                .build()
        }
        .build()

    private val api = Network.create(client)

    private val seta = """{"ID_R":5,"NOME_R":"Seta","POSIZIONE_R":"Milano"}"""

    @Test
    fun restaurantEndpoints() = runBlocking {
        reply = "[$seta]"
        api.getRestaurants()
        assertEquals("GET /api/v1/restaurants", lastRequest)

        api.getRestaurantsByPrefix("S")
        assertEquals("GET /api/v1/restaurants/prefix/S", lastRequest)

        reply = seta
        api.getRestaurant(5)
        assertEquals("GET /api/v1/restaurants/5", lastRequest)

        code = 201
        api.addRestaurant("Trattoria Test", "Bergamo")
        assertEquals(
            "POST /api/v1/restaurants?name=Trattoria%20Test&location=Bergamo",
            lastRequest
        )

        code = 204
        reply = ""
        api.deleteRestaurant(5)
        assertEquals("DELETE /api/v1/restaurants/5", lastRequest)
    }

    @Test
    fun menuEndpoints() = runBlocking {
        reply = """{"id":0,"restaurant":$seta,"piatti":[]}"""
        api.getMenuByRestaurantId(5)
        assertEquals("GET /api/v1/menus/ID/5", lastRequest)

        api.getMenuByRestaurantName("Seta")
        assertEquals("GET /api/v1/menus/name/Seta", lastRequest)

        api.getMenuById(0)
        assertEquals("GET /api/v1/menus/byid/0", lastRequest)

        api.createMenu(6, listOf("Casoncelli", "Polenta taragna"), listOf(12.5, 9.0))
        assertEquals(
            "GET /api/v1/menus/addmenu/6" +
                "?name=Casoncelli&name=Polenta%20taragna&price=12.5&price=9.0",
            lastRequest
        )

        api.addDish(6, "Tiramisu", 5.5)
        assertEquals("GET /api/v1/menus/addpiatto/6?name=Tiramisu&price=5.5", lastRequest)
    }

    @Test
    fun emptyBodyMeansNoMenu() = runBlocking {
        reply = ""
        assertNull(api.getMenuById(999).bodyOrNull())
    }

    @Test
    fun dishInput() {
        assertEquals(Piatto("Tiramisu", 5.5), parsePiatto(" Tiramisu ", "5,5"))
        assertNull(parsePiatto("Pasta, fagioli", "8"))
        assertNull(parsePiatto("", "8"))
        assertNull(parsePiatto("Acqua", "-1"))
        assertNull(parsePiatto("Acqua", "due"))
    }
}
