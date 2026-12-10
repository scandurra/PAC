package com.restaurant.web;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.domain.Menu;
import com.restaurant.domain.MenuService;
import com.restaurant.domain.Piatto;

/**
 * API REST dei menu (Esercizio 3). Il ristorante si indica per nome.
 *
 * <pre>
 * GET  /menus/{restaurantName}          il menu                         200 oppure 404
 * PUT  /menus/{restaurantName}          tutto il menu (lista JSON)      200 oppure 404
 * POST /menus/{restaurantName}/piatti   un piatto (oggetto JSON)        200 oppure 404
 * </pre>
 *
 * Il menu sta sotto /menus e non sotto /restaurants/{...}: li' la variabile e' l'id numerico,
 * qui e' il nome, e mescolarli nello stesso percorso confonderebbe chi usa l'API.
 *
 * Esempi con curl:
 *
 * <pre>
 * curl localhost:8080/menus/Seta
 * curl -X PUT localhost:8080/menus/Baffetto -H "Content-Type: application/json" \
 *      -d '[{"nome":"Pizza margherita","prezzo":8},{"nome":"Fiori di zucca","prezzo":6}]'
 * curl -X POST localhost:8080/menus/Baffetto/piatti -H "Content-Type: application/json" \
 *      -d '{"nome":"Birra","prezzo":5}'
 * </pre>
 *
 * Le modifiche usano PUT e POST con il corpo JSON ({@code @RequestBody}), non GET: una GET
 * non deve mai cambiare i dati sul server.
 */
@RestController
public class MenuWebController {

	private static final Logger log = LoggerFactory.getLogger(MenuWebController.class);

	@Autowired
	private MenuService menuService;

	/* Il menu del ristorante (Esercizio 3, secondo punto). */
	@GetMapping("/menus/{restaurantName}")
	public ResponseEntity<Menu> getMenu(@PathVariable String restaurantName) {
		log.debug("GET /menus/{}", restaurantName);
		Menu menu = menuService.getMenu(restaurantName);
		return menu != null ? ResponseEntity.ok(menu) : ResponseEntity.notFound().build();
	}

	/* Aggiunta diretta di tutto il menu: sostituisce quello che c'era. */
	@PutMapping("/menus/{restaurantName}")
	public ResponseEntity<Menu> setMenu(@PathVariable String restaurantName, @RequestBody List<Piatto> piatti) {
		log.debug("PUT /menus/{} {}", restaurantName, piatti);
		Menu menu = menuService.setMenu(restaurantName, piatti);
		return menu != null ? ResponseEntity.ok(menu) : ResponseEntity.notFound().build();
	}

	/* Aggiunta portata per portata. */
	@PostMapping("/menus/{restaurantName}/piatti")
	public ResponseEntity<Menu> addPiatto(@PathVariable String restaurantName, @RequestBody Piatto piatto) {
		log.debug("POST /menus/{}/piatti {}", restaurantName, piatto);
		Menu menu = menuService.addPiatto(restaurantName, piatto);
		return menu != null ? ResponseEntity.ok(menu) : ResponseEntity.notFound().build();
	}
}
