package com.restaurant.client;

/**
 * Il ristorante come lo vede il client. Basta che i nomi dei componenti coincidano con quelli
 * del JSON del server: {@code {"id":0,"name":"...","location":"..."}}. Jackson riempie il record
 * da solo.
 *
 * Copiare una piccola classe come questa e' meglio che dipendere dall'intero progetto del server:
 * client e server restano indipendenti e si parlano solo attraverso il contratto JSON.
 */
public record Restaurant(long id, String name, String location) {
}
