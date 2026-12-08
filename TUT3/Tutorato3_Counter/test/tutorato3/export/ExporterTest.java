package tutorato3.export;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import tutorato3.model.CounterEntity;
import tutorato3.model.CounterType;

public class ExporterTest {

	private List<CounterEntity> items;

	@Before
	public void setUp() {
		CounterEntity a = new CounterEntity(1, "visite", "marco", CounterType.SIMPLE);
		a.setValue(3);
		CounterEntity b = new CounterEntity(2, "tornello", "anna", CounterType.BOUNDED);
		b.setValue(7);
		items = Arrays.asList(a, b);
	}

	@Test
	public void testCsv() {
		assertEquals("id;name;owner;value\n"
				+ "1;visite;marco;3\n"
				+ "2;tornello;anna;7\n",
				new CsvExporter().export(items));
	}

	@Test
	public void testCsvEmptyListHasOnlyHeader() {
		assertEquals("id;name;owner;value\n", new CsvExporter().export(Collections.emptyList()));
	}

	@Test
	public void testJson() {
		assertEquals("[\n"
				+ "  {\"id\": 1, \"name\": \"visite\", \"owner\": \"marco\", \"value\": 3},\n"
				+ "  {\"id\": 2, \"name\": \"tornello\", \"owner\": \"anna\", \"value\": 7}\n"
				+ "]\n",
				new JsonExporter().export(items));
	}

	@Test
	public void testJsonEscapesQuotes() {
		CounterEntity c = new CounterEntity(1, "a\"b", "x", CounterType.SIMPLE);
		assertTrue(new JsonExporter().export(Arrays.asList(c)).contains("\"name\": \"a\\\"b\""));
	}

	@Test
	public void testHtml() {
		String html = new HtmlExporter().export(items);
		assertTrue(html.startsWith("<table>"));
		assertTrue(html.contains("<td>Visite</td><td>Marco</td>"));   // iniziali maiuscole
		assertTrue(html.endsWith("</table>\n"));
	}

	@Test
	public void testHtmlMarksOnlyTheLastRow() {
		String html = new HtmlExporter().export(items);
		assertEquals(html.indexOf("<!-- fine -->"), html.lastIndexOf("<!-- fine -->"));
		assertTrue(html.indexOf("<!-- fine -->") > html.indexOf("Tornello"));
	}

	@Test
	public void testAllExportersShareTheSameContract() {
		Exporter[] all = { new CsvExporter(), new JsonExporter(), new HtmlExporter() };
		for (Exporter e : all) {
			assertTrue(e.getClass().getSimpleName(), e.export(items).contains("visite")
					|| e.export(items).contains("Visite"));
		}
	}
}
