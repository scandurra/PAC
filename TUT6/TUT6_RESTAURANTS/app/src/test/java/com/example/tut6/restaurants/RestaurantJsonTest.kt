package com.example.tut6.restaurants

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Controlla il contratto con il server senza emulatore: il JSON qui sotto e' copiato da una
 * risposta vera di GET /restaurants del progetto Tutorato5_Restaurant (Spring Boot 4).
 * Se qualcuno cambia i nomi dei campi da una delle due parti, questo test fallisce.
 */
class RestaurantJsonTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun decodesTheSpringResponse() {
        val body = """
            [{"name":"Hostaria dell'Orso","location":"Roma","id":0},
             {"name":"Seta","location":"Milano","id":3}]
        """.trimIndent()

        val restaurants = json.decodeFromString(ListSerializer(Restaurant.serializer()), body)

        assertEquals(2, restaurants.size)
        assertEquals(Restaurant(3, "Seta", "Milano"), restaurants[1])
    }
}
