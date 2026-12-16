package com.example.tut6.restaurants

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Controlla il contratto con il server senza emulatore: i JSON qui sotto hanno la forma delle
 * risposte di Tutorato5_Restaurant_Es3. Se cambiano i nomi dei campi, il test fallisce.
 */
class RestaurantJsonTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun decodesTheRestaurantList() {
        val body = """
            [{"ID_R":0,"NOME_R":"Hostaria dell'Orso","POSIZIONE_R":"Roma"},
             {"ID_R":5,"NOME_R":"Seta","POSIZIONE_R":"Milano"}]
        """.trimIndent()

        val restaurants = json.decodeFromString(ListSerializer(Restaurant.serializer()), body)

        assertEquals(2, restaurants.size)
        assertEquals(Restaurant(5, "Seta", "Milano"), restaurants[1])
    }

    @Test
    fun decodesTheMenu() {
        val body = """
            {"id":0,"restaurant":{"ID_R":5,"NOME_R":"Seta","POSIZIONE_R":"Milano"},
             "piatti":[{"nome":"Pasta al sugo","prezzo":10.0}]}
        """.trimIndent()

        val menu = json.decodeFromString(Menu.serializer(), body)

        assertEquals("Seta", menu.restaurant.name)
        assertEquals(listOf(Piatto("Pasta al sugo", 10.0)), menu.piatti)
    }
}
