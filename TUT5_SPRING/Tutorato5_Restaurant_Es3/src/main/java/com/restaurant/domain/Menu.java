package com.restaurant.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Il menu di un ristorante: il ristorante e la lista dei suoi piatti.
 * In JSON: {@code {"restaurant":{"id":3,"name":"Seta","location":"Milano"},"piatti":[...]}}.
 */
public class Menu {

	private final Restaurant restaurant;
	private final List<Piatto> piatti = new ArrayList<>();

	public Menu(Restaurant restaurant) {
		this.restaurant = Objects.requireNonNull(restaurant, "restaurant must not be null");
	}

	/** Aggiunge un piatto (aggiunta "portata per portata"). */
	public void add(Piatto piatto) {
		piatti.add(Objects.requireNonNull(piatto, "piatto must not be null"));
	}

	/** Aggiunge tutti i piatti della lista (aggiunta "di tutto il menu"). */
	public void addAll(List<Piatto> nuoviPiatti) {
		nuoviPiatti.forEach(this::add);
	}

	public Restaurant getRestaurant() {
		return restaurant;
	}

	/** Copia non modificabile: i piatti si aggiungono solo con add/addAll. */
	public List<Piatto> getPiatti() {
		return List.copyOf(piatti);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(restaurant.getName()).append(" - ").append(restaurant.getLocation()).append(System.lineSeparator());
		piatti.forEach(p -> sb.append("  ").append(p.nome()).append(" - ").append(p.prezzo())
				.append(System.lineSeparator()));
		return sb.toString();
	}
}
