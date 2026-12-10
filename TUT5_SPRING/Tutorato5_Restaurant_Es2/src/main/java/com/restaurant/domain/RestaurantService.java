package com.restaurant.domain;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Logica di business: il controller REST chiama il service, il service usa il repository.
 */
@Service
public class RestaurantService {

	private static final Logger log = LoggerFactory.getLogger(RestaurantService.class);

	// Nelle slide il repository e' creato con "new RestaurantRepository()".
	// Con @Autowired e' Spring a fornirlo (Dependency Injection): cosi' il service si puo'
	// provare anche con un repository diverso (ad esempio in un test).
	@Autowired
	private RestaurantRepository restaurantRepository;

	public Restaurant createRestaurant(String name, String location) {
		log.info("Creating restaurant: {} in {}", name, location);
		Restaurant restaurant = new Restaurant(name, location);
		return restaurantRepository.save(restaurant);
	}

	public List<Restaurant> getAllRestaurants() {
		log.debug("Fetching all restaurants");
		return restaurantRepository.findAll();
	}

	public Restaurant getRestaurant(long id) {
		log.debug("Fetching restaurant by ID: {}", id);
		return restaurantRepository.findById(id);
	}

	public Restaurant getRestaurantByName(String name) {
		log.debug("Fetching restaurant by name: {}", name);
		return restaurantRepository.findByName(name);
	}

	public Restaurant deleteRestaurantByName(String name) {
		log.info("Deleting restaurant by name: {}", name);
		Restaurant r = restaurantRepository.deleteByName(name);
		if (r == null) {
			log.warn("Restaurant not found for deletion: {}", name);
		}
		return r;
	}

	public Restaurant deleteRestaurantById(long id) {
		log.info("Deleting restaurant by id: {}", id);
		Restaurant r = restaurantRepository.deleteById(id);
		if (r == null) {
			log.warn("Restaurant not found for deletion: {}", id);
		}
		return r;
	}

	// ========================== ESERCIZIO 2

	/** Ristoranti il cui nome inizia con il prefisso dato; lista vuota se il prefisso e' vuoto. */
	public List<Restaurant> getRestaurantsByNamePrefix(String prefix) {
		if (prefix == null || prefix.isBlank()) {
			log.warn("Empty prefix, returning no restaurants");
			return List.of();
		}
		return restaurantRepository.findByNameStartingWith(prefix.strip());
	}

	/** Ristoranti di una citta'; lista vuota se la citta' e' vuota. */
	public List<Restaurant> getRestaurantsByLocation(String location) {
		if (location == null || location.isBlank()) {
			log.warn("Empty location, returning no restaurants");
			return List.of();
		}
		return restaurantRepository.findByLocation(location.strip());
	}
}
