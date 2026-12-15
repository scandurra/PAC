import java.io.IOException;

import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

public class Main {
	public static void main(String[] args) {
		String file = args.length > 0 ? args[0] : "libro.xml";
		SaxParser parser = new SaxParser();

		try {
			parser.parseDocument(file);
			System.out.println(parser.getLibro());
		} catch (SAXParseException e) {
			System.out.println("Documento non valido o non ben formato (" + file + ", riga " + e.getLineNumber() + "): " + e.getMessage());
			System.exit(1);
		} catch (SAXException e) {
			System.out.println("Errore SAX: " + e.getMessage());
			System.exit(1);
		} catch (IOException e) {
			System.out.println("Impossibile leggere " + file + ": " + e.getMessage());
			System.exit(2);
		}
	}
}
