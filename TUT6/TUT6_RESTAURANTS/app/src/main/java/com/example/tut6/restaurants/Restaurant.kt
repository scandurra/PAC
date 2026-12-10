package com.example.tut6.restaurants

import kotlinx.serialization.Serializable

/**
 * Il ristorante come arriva dal servizio Spring: {"id":0,"name":"...","location":"..."}.
 * I nomi delle proprieta' devono coincidere con i campi del JSON: e' il contratto con il server.
 */
@Serializable
data class Restaurant(
    val id: Long,
    val name: String,
    val location: String
)
