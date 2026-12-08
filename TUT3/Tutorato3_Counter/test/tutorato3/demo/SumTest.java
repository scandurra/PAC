package tutorato3.demo;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collection;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/** Test parametrico JUnit 4: stessa verifica, una riga di dati per volta. */
@RunWith(Parameterized.class)
public class SumTest {

	// verifica che sum(a, b) == expected
	private final int a;
	private final int b;
	private final int expected;

	public SumTest(int a, int b, int expected) {
		this.a = a;
		this.b = b;
		this.expected = expected;
	}

	@Parameters(name = "{0} + {1} = {2}")
	public static Collection<Object[]> data() {
		return Arrays.asList(new Object[][] {
			{ 0, 0, 0 },
			{ 5, 8, 13 },
			{ -9, 8, -1 },
			{ Integer.MAX_VALUE, 1, Integer.MIN_VALUE } // overflow: lo stesso test lo documenta
		});
	}

	@Test
	public void testSum() {
		assertEquals(expected, Sum.sum(a, b));
	}
}
