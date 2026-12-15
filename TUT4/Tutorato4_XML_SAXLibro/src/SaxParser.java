import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import java.io.*;
import java.util.List;
import java.util.ArrayList;

public class SaxParser extends DefaultHandler {
  private Libro libro;

  // Il testo di un elemento può arrivare a pezzi: lo accumuliamo qui
  private final StringBuilder testo = new StringBuilder();

  public Libro getLibro() {
    return libro;
  }

  public void parseDocument(String path) throws SAXException, IOException {
    SAXParserFactory spf = SAXParserFactory.newInstance();

    // Abbiamo libro.dtd: attiviamo la validazione
    spf.setValidating(true);
    spf.setNamespaceAware(false);

    try {
      SAXParser sp = spf.newSAXParser();
      sp.parse(new File(path), this);
    } catch (ParserConfigurationException e) {
      // Errore di configurazione: non ha senso proseguire
      throw new IllegalStateException(e);
    }
  }

  // Evento di apertura del tag nel file XML
  @Override
  public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
    // Nuovo elemento: azzera il testo accumulato
    testo.setLength(0);

    if (qName.equals("libro")) {
      libro = new Libro();
      libro.setTitolo(attributes.getValue("titolo"));
      libro.setAutore(attributes.getValue("autore"));
      libro.setEditore(attributes.getValue("editore"));
    } else if (qName.equals("prefazione")) {
      // Attributo facoltativo (#IMPLIED): se manca, getValue restituisce null
      libro.setAutorePrefazione(attributes.getValue("autore"));
    }
  }

  // Evento PCDATA nel file XML
  @Override
  public void characters(char[] ch, int start, int length) throws SAXException {
    // append e non "=": il parser può spezzare il testo in più chiamate
    testo.append(ch, start, length);
  }

  // Evento chiusura tag nel file XML
  @Override
  public void endElement(String uri, String localName, String qName) throws SAXException {
    String valore = testo.toString().trim();

    if (qName.equals("prefazione")) {
      libro.setPrefazione(valore);
    } else if (qName.equals("titolo")) {
      // <titolo> compare solo dentro <indice>
      libro.addIndice(valore);
    } else if (qName.equals("capitolo")) {
      libro.addCapitolo(valore);
    }
    testo.setLength(0);
  }

  // Gestione degli errori.
  // Con DefaultHandler error() è vuoto: un documento non valido passerebbe
  // in silenzio. Lo rilanciamo, così la violazione del DTD ferma il parsing.
  @Override
  public void warning(SAXParseException e) throws SAXException {
    System.out.println("WARNING (riga " + e.getLineNumber() + "): " + e.getMessage());
  }

  @Override
  public void error(SAXParseException e) throws SAXException {
    throw e;
  }

  @Override
  public void fatalError(SAXParseException e) throws SAXException {
    throw e;
  }

	// ContentHandler interface methods implementation
	
	@Override
	public void setDocumentLocator(Locator locator) {
		System.out.println("setDocumentLocator " + locator.toString());
	}
	
	@Override
	public void startDocument() throws SAXException {
		System.out.println("startDocument");
		
	}
	
	@Override
	public void endDocument() throws SAXException {
		System.out.println("endDocument");
		
	}
	
	@Override
	public void startPrefixMapping(String prefix, String uri) throws SAXException {
		System.out.println("startPrefixMapping " + prefix + " uri " + uri);
		
	}
	
	@Override
	public void endPrefixMapping(String prefix) throws SAXException {
		System.out.println("endPrefixMapping " + prefix);
		
	}
	
	@Override
	public void ignorableWhitespace(char[] ch, int start, int length) throws SAXException {
		System.out.println("ignorableWhitespace - start " + start + " len " + length);
		
	}
	
	@Override
	public void processingInstruction(String target, String data) throws SAXException {
		System.out.println("processingInstruction - target " + target + " data " + data);
		
	}
	
	@Override
	public void skippedEntity(String name) throws SAXException {
		System.out.println("skippedEntity "+ name);	
	}
}
