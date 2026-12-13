import java.io.File;
import java.util.List;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Deserializzazione con Jackson 3: da testo JSON a oggetti Java.
 *
 * Tre modi di leggere, dal più comodo al più flessibile:
 *  1. un oggetto tipizzato (record) da libro.json;
 *  2. una lista di oggetti da libri.json, con TypeReference;
 *  3. l'albero generico (JsonNode), utile quando la forma del JSON non è fissa.
 *
 * Eseguire con la cartella del progetto come directory di lavoro
 * (in Eclipse è il default), perché i file sono letti con percorso relativo.
 */
public class LeggiLibro {

    public static void main(String[] args) {
        // Il mapper si crea una volta e si riusa: è costoso da costruire
        // e, una volta configurato, è thread-safe.
        JsonMapper mapper = JsonMapper.builder().build();

        // 1. Un oggetto tipizzato.
        // In Jackson 3 le eccezioni (JacksonException) non sono controllate:
        // niente throws obbligatorio, a differenza di Jackson 2.
        Libro libro = mapper.readValue(new File("libro.json"), Libro.class);
        System.out.println("== libro.json ==");
        System.out.println(libro.titolo() + " di " + libro.autore() + " (" + libro.editore() + ")");
        System.out.println("Prefazione di " + libro.prefazione().autore());
        libro.capitoli().forEach(c -> System.out.println("  " + c));

        // 2. Una lista. Libro.class non basta: a runtime Java non sa che è
        // una List<Libro> (type erasure), quindi il tipo completo si passa
        // con una TypeReference (la classe anonima conserva il generico).
        List<Libro> libri = mapper.readValue(new File("libri.json"),
                new TypeReference<List<Libro>>() {});
        System.out.println("\n== libri.json: " + libri.size() + " libri ==");
        for (Libro l : libri) {
            // Il secondo libro non ha la prefazione: il componente vale null.
            // Domanda per la classe: se nel JSON ci fosse "prefazione": null,
            // qui vedremmo una differenza? (No: anche per questo il caso
            // "null o assente" va deciso e documentato.)
            String pref = (l.prefazione() == null) ? "nessuna prefazione" : "prefazione di " + l.prefazione().autore();
            System.out.println("  " + l.titolo() + ": " + l.capitoli().size() + " capitoli, " + pref);
        }

        // 3. L'albero generico: nessuna classe, si naviga per nome.
        // È lo stile di org.json (vedi Tutorato4_JSON): comodo, ma un nome
        // sbagliato si scopre solo a runtime.
        JsonNode radice = mapper.readTree(new File("libro.json"));
        System.out.println("\n== libro.json come albero ==");
        System.out.println("Titolo: " + radice.get("titolo").asString());
        System.out.println("Numero di capitoli: " + radice.get("capitoli").size());
        System.out.println("Campo 'anno' presente? " + radice.has("anno"));
    }
}
