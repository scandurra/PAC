package com.restaurant.client;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Client REST del servizio ristoranti, con le chiamate degli Esercizi 2 (ricerca per iniziale e
 * cancellazione per nome) e 3 (menu). Va usato con il server Tutorato5_Restaurant_Es3.
 */
@SpringBootApplication
public class Tutorato5RestaurantClientApplication {

	private static final Logger log = LoggerFactory.getLogger(Tutorato5RestaurantClientApplication.class);

	/* Per leggere una lista di ristoranti (vedi il punto 1). */
	private static final ParameterizedTypeReference<List<Restaurant>> LISTA_RISTORANTI = new ParameterizedTypeReference<>() {};

	public static void main(String[] args) {
		SpringApplication.run(Tutorato5RestaurantClientApplication.class, args);
	}

	/*
	 * Spring Boot fornisce un RestClient.Builder gia' configurato (ad esempio con Jackson per il
	 * JSON): gli diamo solo l'indirizzo del server, letto da application.properties.
	 * E' l'equivalente di RestClient.create("http://localhost:8080") della slide 41.
	 */
	@Bean
	RestClient restClient(RestClient.Builder builder, @Value("${restaurant.api.base-url}") String baseUrl) {
		return builder.baseUrl(baseUrl).build();
	}

	@Bean
	CommandLineRunner run(RestClient restClient) {
		return args -> {
			try {
				// ========================== ESERCIZIO 1

				// 1) GET /restaurants: tutti i ristoranti.
				// ParameterizedTypeReference dice a Jackson di creare una List<Restaurant>
				// (con ArrayList.class si otterrebbero solo mappe chiave-valore).
				List<Restaurant> all = restClient.get()
						.uri("/restaurants")
						.retrieve()
						.body(LISTA_RISTORANTI);
				log.info("GET /restaurants -> {}", all);

				// 2) POST /restaurants: crea un ristorante. I valori tra graffe vengono codificati
				// nell'URL (lo spazio diventa %20).
				Restaurant created = restClient.post()
						.uri("/restaurants?name={name}&location={location}", "Trattoria Client", "Milano")
						.retrieve()
						.body(Restaurant.class);
				log.info("POST /restaurants -> {}", created);

				// 3) GET /restaurants/{id}: il ristorante appena creato.
				Restaurant byId = restClient.get()
						.uri("/restaurants/{id}", created.id())
						.retrieve()
						.body(Restaurant.class);
				log.info("GET /restaurants/{} -> {}", created.id(), byId);

				// 4) DELETE /restaurants/{id}: la risposta (204) non ha corpo.
				restClient.delete()
						.uri("/restaurants/{id}", created.id())
						.retrieve()
						.toBodilessEntity();
				log.info("DELETE /restaurants/{} eseguita", created.id());

				// 5) Lo stesso GET di prima ora risponde 404: RestClient lo segnala con un'eccezione.
				try {
					restClient.get().uri("/restaurants/{id}", created.id()).retrieve().body(Restaurant.class);
				} catch (HttpClientErrorException.NotFound e) {
					log.info("GET /restaurants/{} -> 404 Not Found, come previsto", created.id());
				}

				// ========================== ESERCIZIO 2

				// 6) Ricerca per iniziale del nome. Il valore "L'" contiene un apostrofo:
				// RestClient lo codifica nell'URL (L%27), il server lo decodifica.
				List<Restaurant> conL = restClient.get()
						.uri("/restaurants/search?prefix={prefix}", "L'")
						.retrieve()
						.body(LISTA_RISTORANTI);
				log.info("GET /restaurants/search?prefix=L' -> {}", conL);

				// 7) Ricerca per citta' (in piu' rispetto alla consegna).
				List<Restaurant> aRoma = restClient.get()
						.uri("/restaurants/search?location={location}", "Roma")
						.retrieve()
						.body(LISTA_RISTORANTI);
				log.info("GET /restaurants/search?location=Roma -> {}", aRoma);

				// 8) Cancellazione per nome.
				restClient.delete()
						.uri("/restaurants?name={name}", "L'Omo")
						.retrieve()
						.toBodilessEntity();
				log.info("DELETE /restaurants?name=L'Omo eseguita");

				// 9) Una seconda cancellazione dello stesso nome risponde 404.
				try {
					restClient.delete().uri("/restaurants?name={name}", "L'Omo").retrieve().toBodilessEntity();
				} catch (HttpClientErrorException.NotFound e) {
					log.info("DELETE /restaurants?name=L'Omo -> 404 Not Found, come previsto");
				}

				// 10) Di nuovo la ricerca del punto 6: L'Omo non c'e' piu'.
				log.info("GET /restaurants/search?prefix=L' -> {}", restClient.get()
						.uri("/restaurants/search?prefix={prefix}", "L'")
						.retrieve()
						.body(LISTA_RISTORANTI));

				// ========================== ESERCIZIO 3

				// 11) Il menu di Seta, creato dal server all'avvio.
				Menu seta = restClient.get()
						.uri("/menus/{restaurantName}", "Seta")
						.retrieve()
						.body(Menu.class);
				log.info("GET /menus/Seta ->\n{}", seta);

				// 12) Tutto il menu di Baffetto in una volta: PUT con una lista JSON nel corpo.
				// body(...) converte la lista di record in JSON con Jackson.
				Menu baffetto = restClient.put()
						.uri("/menus/{restaurantName}", "Baffetto")
						.contentType(MediaType.APPLICATION_JSON)
						.body(List.of(new Piatto("Pizza margherita", 8), new Piatto("Fiori di zucca", 6)))
						.retrieve()
						.body(Menu.class);
				log.info("PUT /menus/Baffetto ->\n{}", baffetto);

				// 13) Un piatto alla volta: POST con un oggetto JSON nel corpo.
				baffetto = restClient.post()
						.uri("/menus/{restaurantName}/piatti", "Baffetto")
						.contentType(MediaType.APPLICATION_JSON)
						.body(new Piatto("Birra media", 5))
						.retrieve()
						.body(Menu.class);
				log.info("POST /menus/Baffetto/piatti ->\n{}", baffetto);

				// 14) Il menu di un ristorante che non esiste: 404.
				try {
					restClient.get().uri("/menus/{restaurantName}", "Nessuno").retrieve().body(Menu.class);
				} catch (HttpClientErrorException.NotFound e) {
					log.info("GET /menus/Nessuno -> 404 Not Found, come previsto");
				}
			} catch (ResourceAccessException e) {
				log.error("Server non raggiungibile: il progetto Tutorato5_Restaurant_Es3 e' avviato? ({})",
						e.getMessage());
			} catch (RestClientException e) {
				log.error("Errore chiamando le API del ristorante", e);
			}
		};
	}
}
