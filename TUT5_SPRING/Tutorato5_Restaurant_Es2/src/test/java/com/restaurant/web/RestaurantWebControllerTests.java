package com.restaurant.web;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.restaurant.domain.Restaurant;
import com.restaurant.domain.RestaurantService;

/**
 * Prova il controller da solo: il service e' sostituito da un mock.
 * Controlla anche il contratto JSON che legge l'app Android (campi id, name, location).
 */
@WebMvcTest(RestaurantWebController.class)
class RestaurantWebControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RestaurantService restaurantService;

	@Test
	void listReturnsJsonWithIdNameLocation() throws Exception {
		Restaurant seta = new Restaurant("Seta", "Milano");
		given(restaurantService.getAllRestaurants()).willReturn(List.of(seta));

		mockMvc.perform(get("/restaurants"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(seta.getId()))
				.andExpect(jsonPath("$[0].name").value("Seta"))
				.andExpect(jsonPath("$[0].location").value("Milano"));
	}

	@Test
	void unknownIdReturns404() throws Exception {
		given(restaurantService.getRestaurant(99L)).willReturn(null);

		mockMvc.perform(get("/restaurants/99")).andExpect(status().isNotFound());
	}

	@Test
	void postCreatesRestaurantAndReturns201() throws Exception {
		Restaurant created = new Restaurant("Da Vittorio", "Brusaporto");
		given(restaurantService.createRestaurant("Da Vittorio", "Brusaporto")).willReturn(created);

		mockMvc.perform(post("/restaurants").param("name", "Da Vittorio").param("location", "Brusaporto"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/restaurants/" + created.getId()))
				.andExpect(jsonPath("$.name").value("Da Vittorio"));
	}

	@Test
	void postWithoutLocationReturns400() throws Exception {
		mockMvc.perform(post("/restaurants").param("name", "Senza citta"))
				.andExpect(status().isBadRequest());
	}

	// ========================== ESERCIZIO 2

	@Test
	void searchByPrefixReturnsMatchingRestaurants() throws Exception {
		given(restaurantService.getRestaurantsByNamePrefix("Ba"))
				.willReturn(List.of(new Restaurant("Baffetto", "Roma")));

		mockMvc.perform(get("/restaurants/search").param("prefix", "Ba"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].name").value("Baffetto"));
	}

	@Test
	void searchWithoutParametersReturns400() throws Exception {
		mockMvc.perform(get("/restaurants/search")).andExpect(status().isBadRequest());
	}

	@Test
	void deleteByNameReturns204ThenUnknownNameReturns404() throws Exception {
		given(restaurantService.deleteRestaurantByName("Baffetto")).willReturn(new Restaurant("Baffetto", "Roma"));
		given(restaurantService.deleteRestaurantByName("Nessuno")).willReturn(null);

		mockMvc.perform(delete("/restaurants").param("name", "Baffetto")).andExpect(status().isNoContent());
		mockMvc.perform(delete("/restaurants").param("name", "Nessuno")).andExpect(status().isNotFound());
	}
}
