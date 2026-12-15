package tutorato3.demo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

public class CounterTest {

	private Counter c;

	@Before
	public void setUp() {
		c = new Counter();
	}

	@Test
	public void testNewCounter() {
		assertEquals(0, c.get());
		assertEquals(7, new Counter(7).get());
	}

	@Test
	public void testInc() {
		assertEquals(1, c.inc());
		assertEquals(2, c.inc());
		assertEquals(3, c.inc());
		assertEquals(8, new Counter(7).inc());
	}

	@Test
	public void testDec() {
		assertEquals(-1, c.dec());
		assertEquals(-2, c.dec());
		assertEquals(-3, c.dec());
		assertEquals(0, new Counter(1).dec());
	}

	@Test
	public void testIncThenDec() {
		c.inc();
		c.inc();
		c.dec();
		assertEquals(1, c.get());
	}

	/**
	 * Test volutamente rosso, da usare a lezione per mostrare un fallimento:
	 * togli @Ignore per vederlo fallire.
	 */
	// @Ignore("Esempio di test rosso per la lezione: togli @Ignore per vederlo fallire")
	@Test
	public void testNewCounterFailure() {
		assertNotEquals(0, c.get());
	}
}
