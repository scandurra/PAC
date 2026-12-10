package com.restaurant.domain;

/**
 * Entita' ristorante.
 *
 * Jackson la serializza in JSON usando i getter: {@code {"id":0,"name":"...","location":"..."}}.
 * I nomi dei campi sono il contratto con i client (anche l'app Android): se cambiano qui,
 * vanno cambiati anche li'.
 */
public class Restaurant {

	/**
	 * Contatore usato per dare un id univoco a ogni ristorante. Va bene per la demo, ma non e'
	 * thread safe: con richieste concorrenti servirebbe un AtomicLong o, meglio, un database.
	 */
	private static long N_RESTAURANT = 0;

	private long id;
	private String name;
	private String location;

	public Restaurant(String name, String location) {
		this.id = N_RESTAURANT++;
		this.name = name;
		this.location = location;
	}

	public long getId() {
		return this.id;
	}

	public String getName() {
		return this.name;
	}

	public String getLocation() {
		return this.location;
	}

	@Override
	public String toString() {
		return "Restaurant{id=" + id + ", name='" + name + "', location='" + location + "'}";
	}
}
