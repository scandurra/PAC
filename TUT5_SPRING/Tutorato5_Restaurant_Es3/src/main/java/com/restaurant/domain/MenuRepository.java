package com.restaurant.domain;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

/**
 * Memorizza un menu per ogni ristorante. Una mappa (id del ristorante -> menu) evita di scorrere
 * tutta la lista a ogni ricerca e garantisce un solo menu per ristorante.
 */
@Repository
public class MenuRepository {

	private static final Logger log = LoggerFactory.getLogger(MenuRepository.class);

	private final Map<Long, Menu> menuPerRistorante = new HashMap<>();

	/** Salva il menu; se il ristorante ne aveva gia' uno, lo sostituisce. */
	public Menu save(Menu menu) {
		long restaurantId = menu.getRestaurant().getId();
		Menu previous = menuPerRistorante.put(restaurantId, menu);
		log.info("Menu {} for restaurantId={} ({} dish(es))", previous == null ? "saved" : "replaced", restaurantId,
				menu.getPiatti().size());
		return menu;
	}

	/** Il menu del ristorante, oppure null se non ne ha ancora uno. */
	public Menu findByRestaurantId(long restaurantId) {
		log.debug("Searching menu by restaurantId={}", restaurantId);
		return menuPerRistorante.get(restaurantId);
	}
}
