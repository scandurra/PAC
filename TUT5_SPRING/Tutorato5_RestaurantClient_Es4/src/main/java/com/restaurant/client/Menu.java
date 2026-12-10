package com.restaurant.client;

import java.util.List;

/**
 * Il menu come lo vede il client:
 * {@code {"restaurant":{"id":3,"name":"Seta","location":"Milano"},"piatti":[...]}}.
 * Jackson riempie anche i record annidati (Restaurant) e le liste (List&lt;Piatto&gt;).
 */
public record Menu(Restaurant restaurant, List<Piatto> piatti) {

	/** Il menu su piu' righe, pronto da stampare. */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(restaurant.name()).append(" - ").append(restaurant.location()).append(System.lineSeparator());
		if (piatti.isEmpty()) {
			sb.append("  (nessun piatto)").append(System.lineSeparator());
		}
		for (Piatto p : piatti) {
			sb.append(String.format("  %-30s %6.2f EUR%n", p.nome(), p.prezzo()));
		}
		return sb.toString();
	}
}
