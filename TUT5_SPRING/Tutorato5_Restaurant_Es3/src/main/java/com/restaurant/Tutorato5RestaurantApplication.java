package com.restaurant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto di ingresso dell'applicazione.
 *
 * {@code @SpringBootApplication} riunisce {@code @SpringBootConfiguration},
 * {@code @EnableAutoConfiguration} e {@code @ComponentScan}: Spring cerca i
 * componenti in questo package ({@code com.restaurant}) e nei sottopackage.
 */
@SpringBootApplication
public class Tutorato5RestaurantApplication {

	private static final Logger log = LoggerFactory.getLogger(Tutorato5RestaurantApplication.class);

	public static void main(String[] args) {
		log.info("Start Restaurant application");
		SpringApplication.run(Tutorato5RestaurantApplication.class, args);
	}
}
