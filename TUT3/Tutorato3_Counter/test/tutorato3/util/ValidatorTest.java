package tutorato3.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class ValidatorTest {

	@Test
	public void testCheckNameOk() {
		Validator.checkName("visite"); // nessuna eccezione
	}

	@Test
	public void testCheckNameBlank() {
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> Validator.checkName("  "));
		assertEquals("Nome vuoto", e.getMessage());
	}

	@Test
	public void testCheckNameTooLong() {
		String tooLong = "x".repeat(31);
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> Validator.checkName(tooLong));
		assertEquals("Nome troppo lungo", e.getMessage());
		Validator.checkName("x".repeat(30)); // il limite è incluso
	}

	@Test
	public void testCheckOwner() {
		Validator.checkOwner("anna");
		assertThrows(IllegalArgumentException.class, () -> Validator.checkOwner(null));
	}

	@Test
	public void testCheckId() {
		assertEquals(42, Validator.checkId("42"));
		assertEquals(-1, Validator.checkId("-1"));
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> Validator.checkId("abc"));
		assertEquals("Id non valido: abc", e.getMessage());
	}
}
