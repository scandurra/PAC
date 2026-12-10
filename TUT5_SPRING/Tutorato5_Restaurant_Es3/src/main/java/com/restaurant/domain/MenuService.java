package com.restaurant.domain;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Servizio separato per i menu (Esercizio 3). Il ristorante si indica per nome, come chiede la
 * consegna; per trovarlo si usa RestaurantService.
 *
 * Qui le dipendenze arrivano dal costruttore invece che da {@code @Autowired} sul campo: se una
 * classe ha un solo costruttore, Spring lo usa da solo. I campi possono cosi' essere final e la
 * classe si puo' creare anche in un test, passando oggetti finti.
 */
@Service
public class MenuService {

	private static final Logger log = LoggerFactory.getLogger(MenuService.class);

	private final MenuRepository menuRepository;
	private final RestaurantService restaurantService;

	public MenuService(MenuRepository menuRepository, RestaurantService restaurantService) {
		this.menuRepository = menuRepository;
		this.restaurantService = restaurantService;
	}

	/**
	 * Il menu del ristorante con questo nome. Se il ristorante esiste ma non ha ancora un menu,
	 * restituisce un menu vuoto; se il ristorante non esiste, restituisce null.
	 */
	public Menu getMenu(String restaurantName) {
		Restaurant restaurant = restaurantService.getRestaurantByName(restaurantName);
		if (restaurant == null) {
			log.warn("Restaurant not found: {}", restaurantName);
			return null;
		}
		Menu menu = menuRepository.findByRestaurantId(restaurant.getId());
		return menu != null ? menu : new Menu(restaurant);
	}

	/** Imposta tutto il menu in una volta, sostituendo quello precedente. Null se il ristorante non esiste. */
	public Menu setMenu(String restaurantName, List<Piatto> piatti) {
		Restaurant restaurant = restaurantService.getRestaurantByName(restaurantName);
		if (restaurant == null) {
			log.warn("Restaurant not found: {}", restaurantName);
			return null;
		}
		Menu menu = new Menu(restaurant);
		menu.addAll(piatti);
		log.info("Setting menu of {} with {} dish(es)", restaurantName, piatti.size());
		return menuRepository.save(menu);
	}

	/** Aggiunge un piatto al menu (creandolo se manca). Null se il ristorante non esiste. */
	public Menu addPiatto(String restaurantName, Piatto piatto) {
		Restaurant restaurant = restaurantService.getRestaurantByName(restaurantName);
		if (restaurant == null) {
			log.warn("Restaurant not found: {}", restaurantName);
			return null;
		}
		Menu menu = menuRepository.findByRestaurantId(restaurant.getId());
		if (menu == null) {
			menu = menuRepository.save(new Menu(restaurant));
		}
		menu.add(piatto);
		log.info("Added {} to the menu of {}", piatto, restaurantName);
		return menu;
	}
}
