package com.restaurant.client;

import java.util.Scanner;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Esercizio 4: chiede all'utente il nome di un ristorante e ne mostra il menu, usando l'API
 * {@code GET /menus/{restaurantName}} del server Tutorato5_Restaurant_Es3 (che va avviato prima).
 *
 * Si possono chiedere piu' ristoranti di seguito; una riga vuota termina il programma.
 */
@SpringBootApplication
public class Tutorato5RestaurantClientApplication {

	public static void main(String[] args) {
		SpringApplication.run(Tutorato5RestaurantClientApplication.class, args);
	}

	@Bean
	RestClient restClient(RestClient.Builder builder, @Value("${restaurant.api.base-url}") String baseUrl) {
		return builder.baseUrl(baseUrl).build();
	}

	@Bean
	CommandLineRunner run(RestClient restClient) {
		return args -> {
			Scanner in = new Scanner(System.in);
			while (true) {
				System.out.print("Nome del ristorante (invio per uscire): ");
				if (!in.hasNextLine()) {
					return;
				}
				String restaurantName = in.nextLine().strip();
				if (restaurantName.isEmpty()) {
					return;
				}
				try {
					// Il nome puo' contenere spazi e apostrofi ("Hostaria dell'Orso"):
					// passato come variabile {restaurantName}, RestClient lo codifica nell'URL.
					Menu menu = restClient.get()
							.uri("/menus/{restaurantName}", restaurantName)
							.retrieve()
							.body(Menu.class);
					System.out.println();
					System.out.println(menu);
				} catch (HttpClientErrorException.NotFound e) {
					System.out.println("Il ristorante \"" + restaurantName + "\" non esiste.");
				} catch (ResourceAccessException e) {
					System.out.println("Server non raggiungibile: il progetto Tutorato5_Restaurant_Es3 e' avviato?");
					return;
				}
			}
		};
	}
}
