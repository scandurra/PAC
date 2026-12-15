import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Libreria di validazione (networknt, serie 3.x, quella per Jackson 3).
// Attenzione: com.networknt.schema.Error NON è java.lang.Error: l'import
// esplicito ha la precedenza, ma il nome può confondere.
import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Come LeggiLibro, ma prima di deserializzare ogni JSON viene VALIDATO
 * con libro.schema.json (JSON Schema, draft 2020-12).
 *
 * Perché serve, se Jackson legge già il file? Jackson controlla solo che il
 * testo sia JSON ben formato e che i campi si possano convertire nei tipi del
 * record. Non controlla "required" (un campo mancante diventa null), né
 * "minItems" (un array vuoto va bene). Lo schema sì: è l'equivalente del
 * DTD/XSD della parte XML.
 *
 *  - ben formato  = sintassi JSON corretta   (lo verifica il parser)
 *  - valido       = ben formato + conforme allo schema (lo verifica lo schema)
 *
 * Eseguire con la cartella del progetto come directory di lavoro.
 */
public class LeggiLibroValidator {

    public static void main(String[] args) throws IOException {
        JsonMapper mapper = JsonMapper.builder().build();

        // Lo schema si carica una volta e si riusa. Se nel file c'è "$schema",
        // il validatore usa quel dialetto; DRAFT_2020_12 è solo il predefinito.
        SchemaRegistry registro = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
        Schema schema = registro.getSchema(
                Files.readString(Path.of("libro.schema.json")), InputFormat.JSON);

        // 1. Un oggetto tipizzato: prima si valida il testo, poi si deserializza.
        String testoLibro = Files.readString(Path.of("libro.json"));
        System.out.println("== libro.json ==");
        if (!valida(schema, testoLibro, "libro.json")) {
            return; // inutile andare avanti con un documento non valido
        }
        Libro libro = mapper.readValue(testoLibro, Libro.class);
        System.out.println(libro.titolo() + " di " + libro.autore() + " (" + libro.editore() + ")");
        System.out.println("Prefazione di " + libro.prefazione().autore());
        libro.capitoli().forEach(c -> System.out.println("  " + c));

        // 2. Una lista. Lo schema descrive UN libro, non un array: si valida
        // quindi ogni elemento a parte (per validare l'array intero servirebbe
        // uno schema con "type": "array" e "items" che rimanda a questo).
        String testoLibri = Files.readString(Path.of("libri.json"));
        System.out.println("\n== libri.json ==");
        JsonNode elenco = mapper.readTree(testoLibri);
        boolean tuttiValidi = true;
        for (int i = 0; i < elenco.size(); i++) {
            String elemento = mapper.writeValueAsString(elenco.get(i));
            tuttiValidi &= valida(schema, elemento, "libri.json[" + i + "]");
        }
        if (tuttiValidi) {
            List<Libro> libri = mapper.readValue(testoLibri, new TypeReference<List<Libro>>() {});
            System.out.println(libri.size() + " libri letti");
            for (Libro l : libri) {
                String pref = (l.prefazione() == null) ? "nessuna prefazione" : "prefazione di " + l.prefazione().autore();
                System.out.println("  " + l.titolo() + ": " + l.capitoli().size() + " capitoli, " + pref);
            }
        }

        // 3. L'albero generico, come in LeggiLibro.
        JsonNode radice = mapper.readTree(testoLibro);
        System.out.println("\n== libro.json come albero ==");
        System.out.println("Titolo: " + radice.get("titolo").asString());
        System.out.println("Numero di capitoli: " + radice.get("capitoli").size());
        System.out.println("Campo 'anno' presente? " + radice.has("anno"));

        // 4. Un JSON ben formato ma NON valido, scritto qui nel codice.
        // Violazioni attese: manca "editore" (required), "anno" non è
        // ammesso (additionalProperties), "indice" è vuoto (minItems),
        // il secondo capitolo è un numero (type).
        String difettoso = """
                {
                  "titolo": "Libro difettoso",
                  "autore": "Anonimo",
                  "anno": 1949,
                  "indice": [],
                  "capitoli": ["Uno", 2]
                }
                """;
        System.out.println("\n== un libro difettoso ==");
        valida(schema, difettoso, "libro difettoso");

        // Domanda per la classe: cosa farebbe Jackson, da solo, con questo testo?
        // (Si fermerebbe sul campo "anno", sconosciuto al record; ma "editore"
        // mancante e "indice" vuoto passerebbero in silenzio.)
    }

    /** Valida un testo JSON e stampa l'esito; restituisce true se è valido. */
    private static boolean valida(Schema schema, String json, String nome) {
        List<Error> errori = schema.validate(json, InputFormat.JSON);
        if (errori.isEmpty()) {
            System.out.println("[OK] " + nome + " è valido");
            return true;
        }
        System.out.println("[NON VALIDO] " + nome + ": " + errori.size() + " violazioni");
        for (Error e : errori) {
            System.out.println("   - " + e.getMessage());
        }
        return false;
    }
}
