import java.io.File;
import java.util.List;

import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Serializzazione con Jackson 3: da oggetto Java a testo JSON.
 * È il percorso inverso di LeggiLibro, ed è quello che fa Spring
 * quando un @RestController restituisce un oggetto.
 *
 * Confronto con Tutorato4_XML_DOMCreate: là ogni nodo si crea e si aggancia
 * a mano; qui si costruisce l'oggetto e Jackson produce il testo.
 */
public class ScriviLibro {

    public static void main(String[] args) {
        JsonMapper mapper = JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT) // JSON leggibile, su più righe
                .build();

        Libro libro = new Libro(
                "Il signore delle mosche",
                "W. Golding",
                "Mondadori",
                null, // nessuna prefazione
                List.of("Parte unica"),
                List.of("1. Il suono della conchiglia...", "2. Fuoco sulla montagna..."));

        // Su stdout
        System.out.println(mapper.writeValueAsString(libro));

        // Su file: Jackson scrive sempre in UTF-8, il problema di codifica
        // visto con DOM qui non si presenta.
        mapper.writeValue(new File("libro_out.json"), libro);
        System.out.println("\nScritto libro_out.json");

        // Domanda per la classe: nel JSON prodotto compare "prefazione": null.
        // È quello che vogliamo, o sarebbe meglio omettere il campo?
        // (Si sceglie con @JsonInclude(JsonInclude.Include.NON_NULL) sul record.)
    }
}
