package tutorato3.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

import tutorato3.model.CounterEntity;
import tutorato3.model.CounterType;
import tutorato3.model.Operation;
import tutorato3.repository.InMemoryCounterRepository;

public class CounterServiceTest {

	private CounterService service;

	@Before
	public void setUp() {
		// repository vero ma in memoria: nessun file, nessun mock
		service = new CounterService(new InMemoryCounterRepository());
	}

	private int create(CounterType type) {
		return service.create("prova", "anna", type).getId();
	}

	// ---- creazione e ricerca ----

	@Test
	public void testCreateAssignsIncreasingIds() {
		assertEquals(1, create(CounterType.SIMPLE));
		assertEquals(2, create(CounterType.SIMPLE));
		assertEquals(2, service.findAll().size());
	}

	@Test
	public void testCreateStartsFromZero() {
		assertEquals(0, service.create("a", "b", CounterType.SIMPLE).getValue());
	}

	@Test
	public void testCreateRejectsInvalidData() {
		assertThrows(IllegalArgumentException.class,
				() -> service.create("", "anna", CounterType.SIMPLE));
		assertThrows(IllegalArgumentException.class,
				() -> service.create("visite", " ", CounterType.SIMPLE));
		assertTrue(service.findAll().isEmpty());
	}

	@Test
	public void testGetMissing() {
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> service.get(99));
		assertEquals("Contatore inesistente: 99", e.getMessage());
	}

	// ---- SIMPLE ----

	@Test
	public void testSimpleIncDec() {
		int id = create(CounterType.SIMPLE);
		assertEquals(1, service.apply(id, Operation.INC).getValue());
		assertEquals(2, service.apply(id, Operation.INC).getValue());
		assertEquals(1, service.apply(id, Operation.DEC).getValue());
	}

	@Test
	public void testSimpleCanGoNegative() {
		int id = create(CounterType.SIMPLE);
		assertEquals(-1, service.apply(id, Operation.DEC).getValue());
	}

	@Test
	public void testReset() {
		int id = create(CounterType.SIMPLE);
		service.apply(id, Operation.INC);
		service.apply(id, Operation.INC);
		assertEquals(0, service.apply(id, Operation.RESET).getValue());
	}

	// ---- BOUNDED: da 0 a 10 ----

	@Test
	public void testBoundedStopsAtTop() {
		int id = create(CounterType.BOUNDED);
		for (int i = 0; i < 15; i++) {
			service.apply(id, Operation.INC);
		}
		assertEquals(10, service.get(id).getValue());
	}

	@Test
	public void testBoundedStopsAtZero() {
		int id = create(CounterType.BOUNDED);
		assertEquals(0, service.apply(id, Operation.DEC).getValue());
	}

	// ---- CYCLIC: 0..9 e poi si ricomincia ----

	@Test
	public void testCyclicWrapsAround() {
		int id = create(CounterType.CYCLIC);
		for (int i = 0; i < 10; i++) {
			service.apply(id, Operation.INC);
		}
		assertEquals(0, service.get(id).getValue());
	}

	@Test
	public void testCyclicDecFromZeroGoesToNine() {
		int id = create(CounterType.CYCLIC);
		assertEquals(9, service.apply(id, Operation.DEC).getValue());
	}

	// ---- notifiche (dipendenza circolare servizio <-> notifiche) ----

	@Test
	public void testNotificationIsSentOnChange() {
		NotificationService notifications = new NotificationService(service);
		service.setNotificationService(notifications);
		int id = create(CounterType.SIMPLE);

		service.apply(id, Operation.INC);

		assertEquals(1, notifications.getSent().size());
		assertTrue(notifications.getSent().get(0).contains("prova = 1"));
	}

	// ---- comandi in blocco ----

	@Test
	public void testApplyBatchCountsOnlyValidCommands() {
		int id = create(CounterType.SIMPLE);
		int done = service.applyBatch(Arrays.asList(
				id + ":inc",    // valido (anche in minuscolo)
				id + ":INC",    // valido
				"99:INC",       // contatore inesistente
				id + ":SALTA",  // operazione sconosciuta
				"xx:INC",       // id non numerico
				"incompleto",   // formato errato
				null));         // elemento nullo
		assertEquals(2, done);
		assertEquals(2, service.get(id).getValue());
	}

	@Test
	public void testApplyReturnsTheStoredObject() {
		int id = create(CounterType.SIMPLE);
		CounterEntity c = service.apply(id, Operation.INC);
		assertEquals(c.getValue(), service.get(id).getValue());
	}
}
