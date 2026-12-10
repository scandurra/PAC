package com.restaurant.client;

import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Verifica che l'applicazione parta e che il RestClient venga creato.
 *
 * Il CommandLineRunner e' sostituito da un oggetto finto (mock) che non fa nulla: senza questa
 * riga Spring lo eseguirebbe anche durante il test, e il test dipenderebbe dal server avviato.
 */
@SpringBootTest
class Tutorato5RestaurantClientApplicationTests {

	@MockitoBean
	private CommandLineRunner run;

	@Test
	void contextLoads() {
	}

}
