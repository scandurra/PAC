package com.example.tut6.restaurants

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Il JSON del servizio Spring Tutorato5_Restaurant_Es3: e' il contratto con il server.
 * Dove il nome nel JSON e' diverso da quello della proprieta' serve @SerialName.
 */

/** {"ID_R":5,"NOME_R":"Seta","POSIZIONE_R":"Milano"} */
@Serializable
data class Restaurant(
    @SerialName("ID_R") val id: Long,
    @SerialName("NOME_R") val name: String,
    @SerialName("POSIZIONE_R") val location: String
)

/** {"nome":"Pasta al sugo","prezzo":10.0} */
@Serializable
data class Piatto(
    val nome: String,
    val prezzo: Double
)

/** {"id":0,"restaurant":{...},"piatti":[...]} */
@Serializable
data class Menu(
    val id: Long,
    val restaurant: Restaurant,
    val piatti: List<Piatto>
)
