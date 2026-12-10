package com.restaurant.client;

/**
 * Un piatto come lo vede il client: {@code {"nome":"...","prezzo":10.0}}.
 */
public record Piatto(String nome, double prezzo) {
}
