package com.restaurant;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifica che l'applicazione parta. Il test deve stare nel package dell'applicazione
 * (com.restaurant) o in un suo sottopackage, altrimenti @SpringBootTest non trova la classe
 * annotata con @SpringBootApplication.
 */
@SpringBootTest
class RistoranteApplicationTests {

	@Test
	void contextLoads() {
	}

}
