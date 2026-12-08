package tutorato3.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class HelperTest {

	@Test
	public void testAverage() {
		assertEquals(2.5, Helper.average(new int[] { 1, 2, 3, 4 }), 1e-9);
		assertEquals(0.0, Helper.average(new int[0]), 1e-9);
	}

	@Test
	public void testIsEven() {
		assertTrue(Helper.isEven(4));
		assertTrue(Helper.isEven(0));
		assertFalse(Helper.isEven(7));
		assertFalse(Helper.isEven(-3));
	}

	@Test
	public void testJoin() {
		assertEquals("a, b, c", Helper.join(Arrays.asList("a", "b", "c"), ", "));
		assertEquals("", Helper.join(Collections.emptyList(), ", "));
	}

	@Test
	public void testBytesToHex() {
		assertEquals("00ff10", Helper.bytesToHex(new byte[] { 0, (byte) 255, 16 }));
	}

	@Test
	public void testRandomBetweenStaysInRange() {
		for (int i = 0; i < 200; i++) {
			int v = Helper.randomBetween(3, 5);
			assertTrue(v >= 3 && v <= 5);
		}
	}
}
