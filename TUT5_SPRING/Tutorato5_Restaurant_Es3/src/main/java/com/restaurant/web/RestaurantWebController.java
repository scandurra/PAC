package com.restaurant.web;

import java.net.URI;
import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.domain.Restaurant;
import com.restaurant.domain.RestaurantService;

/**
 * API REST dei ristoranti. Contratto (usato anche dall'app Android):
 *
 * <pre>
 * GET    /restaurants                   elenco             200
 * GET    /restaurants/{id}              un ristorante      200 oppure 404
 * POST   /restaurants                   crea (name, location come parametri di form o query)  201
 * DELETE /restaurants/{id}              cancella           204 oppure 404
 *
 * Esercizio 2
 * GET    /restaurants/search?prefix=Tr  nomi che iniziano per "Tr"   200 (anche lista vuota)
 * GET    /restaurants/search?location=Roma                           200
 * DELETE /restaurants?name=Baffetto     cancella per nome  204 oppure 404
 * </pre>
 */
@RestController
public class RestaurantWebController {

	private static final Logger log = LoggerFactory.getLogger(RestaurantWebController.class);

	@Autowired
	private RestaurantService restaurantService;

	/* Elenco di tutti i ristoranti (slide Android, "Passo 1 - Lato Spring"). */
	@GetMapping("/restaurants")
	public Collection<Restaurant> getRestaurants() {
		log.debug("GET /restaurants");
		return restaurantService.getAllRestaurants();
	}

	/* Trova il ristorante con restaurantId: 200 se esiste, 404 altrimenti. */
	@GetMapping("/restaurants/{restaurantId}")
	public ResponseEntity<Restaurant> getRestaurant(@PathVariable Long restaurantId) {
		log.debug("GET /restaurants/{}", restaurantId);
		Restaurant restaurant = restaurantService.getRestaurant(restaurantId);
		return restaurant != null ? ResponseEntity.ok(restaurant) : ResponseEntity.notFound().build();
	}

	/*
	 * Crea un nuovo ristorante. Si chiama con name=Prova&location=Roma nel corpo (form) oppure
	 * nella query string. Risponde 201 Created con l'header Location e il ristorante creato.
	 */
	@PostMapping("/restaurants")
	public ResponseEntity<Restaurant> addRestaurant(@RequestParam(defaultValue = "") String name,
			@RequestParam String location) {
		log.debug("POST /restaurants name={} location={}", name, location);
		Restaurant restaurant = restaurantService.createRestaurant(name, location);
		return ResponseEntity.created(URI.create("/restaurants/" + restaurant.getId())).body(restaurant);
	}

	/* Cancella il ristorante con restaurantId: 204 se c'era, 404 altrimenti. */
	@DeleteMapping("/restaurants/{restaurantId}")
	public ResponseEntity<Void> deleteRestaurant(@PathVariable Long restaurantId) {
		log.debug("DELETE /restaurants/{}", restaurantId);
		Restaurant deleted = restaurantService.deleteRestaurantById(restaurantId);
		return deleted != null ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}

	// ========================== ESERCIZIO 2

	/*
	 * Ricerca per iniziale del nome (?prefix=) oppure per citta' (?location=).
	 * "/restaurants/search" non va in conflitto con "/restaurants/{restaurantId}": Spring sceglie
	 * sempre il percorso piu' specifico, cioe' quello senza variabili.
	 * Senza nessuno dei due parametri la richiesta non ha senso: 400 Bad Request.
	 */
	@GetMapping("/restaurants/search")
	public ResponseEntity<Collection<Restaurant>> searchRestaurants(@RequestParam(required = false) String prefix,
			@RequestParam(required = false) String location) {
		log.debug("GET /restaurants/search prefix={} location={}", prefix, location);
		if (prefix != null) {
			return ResponseEntity.ok(restaurantService.getRestaurantsByNamePrefix(prefix));
		}
		if (location != null) {
			return ResponseEntity.ok(restaurantService.getRestaurantsByLocation(location));
		}
		return ResponseEntity.badRequest().build();
	}

	/*
	 * Cancella un ristorante dato il nome: DELETE /restaurants?name=Baffetto.
	 * Il nome va nella query string (e non nel percorso) perche' puo' contenere spazi e apostrofi;
	 * il client lo codifica, ad esempio "L'Omo" diventa L%27Omo.
	 */
	@DeleteMapping("/restaurants")
	public ResponseEntity<Void> deleteRestaurantByName(@RequestParam String name) {
		log.debug("DELETE /restaurants?name={}", name);
		Restaurant deleted = restaurantService.deleteRestaurantByName(name);
		return deleted != null ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}
}
