package tutorato3.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import tutorato3.model.CounterEntity;
import tutorato3.model.CounterType;

public class FileCounterRepositoryTest {

	/** Cartella temporanea creata prima di ogni test e cancellata dopo. */
	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	private Path file;

	@Before
	public void setUp() throws IOException {
		file = folder.newFile("counters.txt").toPath();
		// il file esiste ma è vuoto: equivale a un archivio nuovo
	}

	@Test
	public void testStartsEmpty() {
		assertTrue(new FileCounterRepository(file).findAll().isEmpty());
	}

	@Test
	public void testDataSurvivesReload() {
		FileCounterRepository first = new FileCounterRepository(file);
		CounterEntity c = new CounterEntity(first.nextId(), "visite", "marco", CounterType.BOUNDED);
		c.setValue(4);
		first.save(c);

		FileCounterRepository second = new FileCounterRepository(file);
		CounterEntity loaded = second.findById(c.getId()).get();
		assertEquals("visite", loaded.getName());
		assertEquals("marco", loaded.getOwner());
		assertEquals(CounterType.BOUNDED, loaded.getType());
		assertEquals(4, loaded.getValue());
	}

	@Test
	public void testNextIdContinuesAfterReload() {
		FileCounterRepository first = new FileCounterRepository(file);
		first.save(new CounterEntity(first.nextId(), "a", "x", CounterType.SIMPLE));
		first.save(new CounterEntity(first.nextId(), "b", "x", CounterType.SIMPLE));

		FileCounterRepository second = new FileCounterRepository(file);
		assertEquals(3, second.nextId());
	}

	@Test
	public void testDeleteIsPersisted() {
		FileCounterRepository first = new FileCounterRepository(file);
		CounterEntity c = new CounterEntity(first.nextId(), "a", "x", CounterType.SIMPLE);
		first.save(c);
		assertTrue(first.delete(c.getId()));

		assertFalse(new FileCounterRepository(file).findById(c.getId()).isPresent());
	}
}
