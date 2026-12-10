package com.restaurant.init;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.restaurant.domain.RestaurantService;

/**
 * Inserisce alcuni ristoranti di prova all'avvio.
 *
 * {@code @Component} dice a Spring di gestire questa classe; il metodo {@code run} e' richiesto
 * dall'interfaccia {@link CommandLineRunner}, che Spring chiama subito dopo l'avvio.
 */
@Component
public class InitRestaurantDb implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(InitRestaurantDb.class);

	@Autowired
	private RestaurantService restaurantService;

	// In alternativa a @Autowired sul campo: un costruttore unico, e Spring lo usa da solo.
	// public InitRestaurantDb(RestaurantService restaurantService) {
	// 	this.restaurantService = restaurantService;
	// }

	@Override
	public void run(String... args) {
		if (!restaurantService.getAllRestaurants().isEmpty()) {
			log.info("Database already contains data, skipping init");
			return;
		}
		log.info("Initializing database with sample data...");
		restaurantService.createRestaurant("Hostaria dell'Orso", "Roma");
		restaurantService.createRestaurant("Baffetto", "Roma");
		restaurantService.createRestaurant("L'Omo", "Roma");
		restaurantService.createRestaurant("Seta", "Milano");
		restaurantService.createRestaurant("L'Anonimo", "Dalmine");
		restaurantService.createRestaurant("Osteria dell'Oste", "Roma");
		log.info("Sample restaurant created: {}", restaurantService.getRestaurant(1));
	}
}
