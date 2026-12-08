package tutorato3.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import tutorato3.model.CounterEntity;
import tutorato3.model.CounterType;

public class InMemoryCounterRepositoryTest {

	private InMemoryCounterRepository repo;

	@Before
	public void setUp() {
		repo = new InMemoryCounterRepository();
	}

	private CounterEntity newCounter(String name) {
		return new CounterEntity(repo.nextId(), name, "anna", CounterType.SIMPLE);
	}

	@Test
	public void testNextIdIsIncreasing() {
		assertEquals(1, repo.nextId());
		assertEquals(2, repo.nextId());
	}

	@Test
	public void testSaveAndFind() {
		CounterEntity c = newCounter("visite");
		repo.save(c);
		assertTrue(repo.findById(c.getId()).isPresent());
		assertSame(c, repo.findById(c.getId()).get());
	}

	@Test
	public void testFindMissing() {
		assertFalse(repo.findById(99).isPresent());
	}

	@Test
	public void testFindAllKeepsInsertionOrder() {
		repo.save(newCounter("a"));
		repo.save(newCounter("b"));
		repo.save(newCounter("c"));
		assertEquals("a", repo.findAll().get(0).getName());
		assertEquals("c", repo.findAll().get(2).getName());
	}

	@Test
	public void testDelete() {
		CounterEntity c = newCounter("visite");
		repo.save(c);
		assertTrue(repo.delete(c.getId()));
		assertFalse(repo.delete(c.getId()));
		assertTrue(repo.findAll().isEmpty());
	}
}
