package tutorato3.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StringUtilsTest {

	@Test
	public void testIsBlank() {
		assertTrue(StringUtils.isBlank(null));
		assertTrue(StringUtils.isBlank(""));
		assertTrue(StringUtils.isBlank("   "));
		assertFalse(StringUtils.isBlank(" a "));
	}

	@Test
	public void testCapitalize() {
		assertEquals("Marco", StringUtils.capitalize("marco"));
		assertEquals("Marco", StringUtils.capitalize("Marco"));
		assertEquals("", StringUtils.capitalize(""));
		assertNull(StringUtils.capitalize(null));
	}

	@Test
	public void testPad() {
		assertEquals("ab   ", StringUtils.pad("ab", 5));
		assertEquals("abcdef", StringUtils.pad("abcdef", 3));
	}

	@Test
	public void testTruncate() {
		assertEquals("abc...", StringUtils.truncate("abcdefgh", 3));
		assertEquals("abc", StringUtils.truncate("abc", 3));
		assertNull(StringUtils.truncate(null, 3));
	}

	@Test
	public void testEscape() {
		assertEquals("a\\\"b\\\\c", StringUtils.escape("a\"b\\c"));
	}
}
