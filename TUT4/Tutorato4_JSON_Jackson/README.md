# Tutorato4_JSON_Jackson

JSON con Jackson 3: lo stesso "libro" dell'esercizio XML (`Tutorato4_XML_SAXLibro`), in JSON.

## Aprire il progetto

È un progetto **Maven** (a differenza degli altri di TUT4, che hanno i jar in `lib`):
Eclipse → *File → Import → Maven → Existing Maven Projects* → questa cartella.
Al primo import Maven scarica Jackson da Internet. Serve Java 17 o successivo.

Da terminale: `mvn compile exec:java -Dexec.mainClass=LeggiLibro` (oppure dall'IDE: *Run As → Java Application*).
Eseguire dalla cartella del progetto: i file JSON sono letti con percorso relativo.

## Contenuto

| File | Cosa mostra |
|---|---|
| `libro.json` | il libro in JSON (gli attributi XML diventano campi) |
| `libri.json` | un array di libri; il secondo non ha la prefazione |
| `libro.schema.json` | JSON Schema (draft 2020-12): l'equivalente del DTD/XSD |
| `Libro.java` | il modello come `record` (con `Prefazione` annidato) |
| `LeggiLibro.java` | deserializzazione: oggetto tipizzato, lista con `TypeReference`, albero `JsonNode` |
| `LeggiLibroValidator.java` | come `LeggiLibro`, ma valida ogni JSON con `libro.schema.json` prima di leggerlo |
| `ScriviLibro.java` | serializzazione: da `record` a JSON, su stdout e in `libro_out.json` |

## Validare con lo schema

**Da codice:** `LeggiLibroValidator` usa `com.networknt:json-schema-validator` (serie 3.x, per Jackson 3).
Valida `libro.json` e ogni libro di `libri.json`, poi mostra un libro difettoso con le violazioni trovate.
Da terminale: `mvn compile exec:java -Dexec.mainClass=LeggiLibroValidator`.

**Senza codice:** un validatore online per JSON Schema, incollando `libro.schema.json` e `libro.json`.

Prove da fare: togliere `"editore"` (manca un campo `required`), aggiungere `"anno": 1949`
(vietato da `additionalProperties: false`), svuotare `"capitoli"` (`minItems: 1`).
Confronto con `LeggiLibro`: Jackson da solo rifiuta il campo sconosciuto ma lascia passare
il campo mancante (vale `null`) e l'array vuoto.
