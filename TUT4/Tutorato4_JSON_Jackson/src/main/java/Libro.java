import java.util.List;

/**
 * Modello del libro: la stessa struttura di libro.xml (TUT4 SAXLibro),
 * scritta come record. Jackson associa ogni campo JSON al componente
 * del record con lo stesso nome.
 *
 * Confronto con l'XML: là titolo, autore ed editore erano attributi;
 * in JSON la distinzione elemento/attributo non esiste, sono tutti campi.
 */
public record Libro(String titolo,
                    String autore,
                    String editore,
                    Prefazione prefazione, // facoltativa: se manca nel JSON vale null
                    List<String> indice,
                    List<String> capitoli) {

    public record Prefazione(String autore, String testo) {}
}
