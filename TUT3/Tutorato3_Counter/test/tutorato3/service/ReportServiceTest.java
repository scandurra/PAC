package tutorato3.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

import tutorato3.export.CsvExporter;
import tutorato3.model.CounterEntity;
import tutorato3.model.CounterType;
import tutorato3.repository.InMemoryCounterRepository;

public class ReportServiceTest {

	private InMemoryCounterRepository repo;
	private ReportService report;

	@Before
	public void setUp() {
		repo = new InMemoryCounterRepository();
		report = new ReportService(repo);
		add("a", 1);
		add("b", 5);
		add("c", 3);
	}

	private void add(String name, int value) {
		CounterEntity c = new CounterEntity(repo.nextId(), name, "anna", CounterType.SIMPLE);
		c.setValue(value);
		repo.save(c);
	}

	@Test
	public void testSummary() {
		String s = report.summary();
		assertTrue(s.startsWith("Report del "));   // la data cambia: si controlla il resto
		assertTrue(s.endsWith("3 contatori, media 3.0"));
	}

	@Test
	public void testTopIsSortedByValueDescending() {
		List<CounterEntity> top = report.top(2);
		assertEquals(2, top.size());
		assertEquals("b", top.get(0).getName());
		assertEquals("c", top.get(1).getName());
	}

	@Test
	public void testTopWithNLargerThanSize() {
		assertEquals(3, report.top(10).size());
	}

	@Test
	public void testExportDelegatesToTheExporter() {
		String csv = report.export(new CsvExporter());
		assertTrue(csv.startsWith("id;name;owner;value\n"));
		assertTrue(csv.contains("2;b;anna;5\n"));
	}
}
