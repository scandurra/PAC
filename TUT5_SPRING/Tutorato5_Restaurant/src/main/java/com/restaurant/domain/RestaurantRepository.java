package com.restaurant.domain;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

/**
 * Memorizza i ristoranti. In un'applicazione vera parlerebbe con un database; qui, per
 * semplicita', usa una lista in memoria.
 *
 * {@code @Repository} e' un {@code @Component}: Spring crea un'unica istanza e la inietta
 * dove serve (nel service).
 */
@Repository
public class RestaurantRepository {

	private static final Logger log = LoggerFactory.getLogger(RestaurantRepository.class);

	private final List<Restaurant> listaRistoranti = new ArrayList<>();

	public Restaurant save(Restaurant restaurant) {
		log.debug("Saving restaurant: {}", restaurant.getName());
		listaRistoranti.add(restaurant);
		log.info("Restaurant saved successfully. Total: {}", listaRistoranti.size());
		return restaurant;
	}

	/**
	 * Restituisce una copia non modificabile: chi la riceve non puo' alterare la lista interna.
	 */
	public List<Restaurant> findAll() {
		log.debug("Retrieving all restaurants. Count: {}", listaRistoranti.size());
		return List.copyOf(listaRistoranti);
	}

	public Restaurant findByName(String name) {
		log.debug("Searching restaurant by name: {}", name);
		for (Restaurant r : listaRistoranti) {
			if (r.getName().equals(name)) {
				log.debug("Restaurant found: {} (ID: {})", name, r.getId());
				return r;
			}
		}
		log.debug("Restaurant not found: {}", name);
		return null;
	}

	public Restaurant findById(long id) {
		log.debug("Searching restaurant by ID: {}", id);
		for (Restaurant r : listaRistoranti) {
			if (r.getId() == id) {
				log.debug("Restaurant found: {} (ID: {})", r.getName(), id);
				return r;
			}
		}
		log.debug("Restaurant not found by ID: {}", id);
		return null;
	}

	public Restaurant deleteByName(String name) {
		Restaurant r = findByName(name);
		if (r != null) {
			listaRistoranti.remove(r);
			log.info("Restaurant deleted: {}. Remaining: {}", r, listaRistoranti.size());
		}
		return r;
	}

	public Restaurant deleteById(long id) {
		Restaurant r = findById(id);
		if (r != null) {
			listaRistoranti.remove(r);
			log.info("Restaurant deleted: {}. Remaining: {}", r, listaRistoranti.size());
		}
		return r;
	}
}
