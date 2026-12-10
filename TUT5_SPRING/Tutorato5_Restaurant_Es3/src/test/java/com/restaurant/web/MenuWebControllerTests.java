package com.restaurant.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.restaurant.domain.Menu;
import com.restaurant.domain.MenuService;
import com.restaurant.domain.Piatto;
import com.restaurant.domain.Restaurant;

/**
 * Prova il controller dei menu con il service sostituito da un mock.
 */
@WebMvcTest(MenuWebController.class)
class MenuWebControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private MenuService menuService;

	private static Menu menuDiSeta() {
		Menu menu = new Menu(new Restaurant("Seta", "Milano"));
		menu.add(new Piatto("Pasta al sugo", 10));
		return menu;
	}

	@Test
	void getMenuReturnsRestaurantAndDishes() throws Exception {
		given(menuService.getMenu("Seta")).willReturn(menuDiSeta());

		mockMvc.perform(get("/menus/Seta"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.restaurant.name").value("Seta"))
				.andExpect(jsonPath("$.piatti[0].nome").value("Pasta al sugo"))
				.andExpect(jsonPath("$.piatti[0].prezzo").value(10.0));
	}

	@Test
	void getMenuOfUnknownRestaurantReturns404() throws Exception {
		given(menuService.getMenu("Nessuno")).willReturn(null);

		mockMvc.perform(get("/menus/Nessuno")).andExpect(status().isNotFound());
	}

	@Test
	void putReadsJsonListOfDishes() throws Exception {
		List<Piatto> piatti = List.of(new Piatto("Pizza", 8), new Piatto("Birra", 5));
		Menu menu = new Menu(new Restaurant("Baffetto", "Roma"));
		menu.addAll(piatti);
		given(menuService.setMenu("Baffetto", piatti)).willReturn(menu);

		mockMvc.perform(put("/menus/Baffetto").contentType(MediaType.APPLICATION_JSON)
				.content("[{\"nome\":\"Pizza\",\"prezzo\":8},{\"nome\":\"Birra\",\"prezzo\":5}]"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.piatti.length()").value(2));
	}

	@Test
	void postAddsOneDish() throws Exception {
		Menu menu = menuDiSeta();
		menu.add(new Piatto("Tiramisu", 6));
		given(menuService.addPiatto(eq("Seta"), any(Piatto.class))).willReturn(menu);

		mockMvc.perform(post("/menus/Seta/piatti").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nome\":\"Tiramisu\",\"prezzo\":6}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.piatti[1].nome").value("Tiramisu"));
	}

	@Test
	void dishWithNegativePriceReturns400() throws Exception {
		mockMvc.perform(post("/menus/Seta/piatti").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nome\":\"Sconto\",\"prezzo\":-1}"))
				.andExpect(status().isBadRequest());
		verifyNoInteractions(menuService);
	}
}
