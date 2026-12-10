package com.restaurant.domain;

/**
 * Un piatto del menu. E' un {@code record}: classe immutabile con costruttore, accessor
 * ({@code nome()}, {@code prezzo()}), {@code equals}, {@code hashCode} e {@code toString}
 * generati dal compilatore. Jackson lo converte da e verso JSON: {@code {"nome":"...","prezzo":10.0}}.
 *
 * Il costruttore "compatto" controlla i dati: se arriva un JSON con nome vuoto o prezzo negativo,
 * la conversione fallisce e Spring risponde 400 Bad Request.
 */
public record Piatto(String nome, double prezzo) {

	public Piatto {
		if (nome == null || nome.isBlank()) {
			throw new IllegalArgumentException("Il nome del piatto e' obbligatorio");
		}
		if (prezzo < 0) {
			throw new IllegalArgumentException("Il prezzo non puo' essere negativo");
		}
	}
}
