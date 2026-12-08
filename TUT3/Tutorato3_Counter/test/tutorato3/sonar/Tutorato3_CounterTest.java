package tutorato3.sonar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Test della classe con i difetti per SonarQube.
 * Copertura volutamente parziale (EclEmma): dayName() è provato solo in parte,
 * findByUser() non è provato affatto (servirebbe un database).
 */
public class Tutorato3_CounterTest {

	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	private Tutorato3_Counter c;

	@Before
	public void setUp() {
		c = new Tutorato3_Counter();
	}

	@Test
	public void testIncAndDec() {
		assertEquals(1, c.inc());
		assertEquals(2, c.inc());
		assertEquals(1, c.dec());
	}

	@Test
	public void testDecDoesNotGoBelowZero() {
		assertEquals(0, c.dec());
	}

	@Test
	public void testReset() {
		c.inc();
		c.reset();
		assertEquals(0, c.count);
	}

	@Test
	public void testDescribeTrims() {
		assertEquals("prova", c.describe("  prova  "));
	}

	/** Documenta il bug: il metodo non gestisce null (NullPointerException). */
	@Test(expected = NullPointerException.class)
	public void testDescribeNullThrows() {
		c.describe(null);
	}

	/**
	 * Fallirebbe: isReset() confronta con == e non con equals().
	 * Togli @Ignore per vedere il test rosso, poi correggi il metodo.
	 */
	@Ignore("Mostra il bug del confronto con ==")
	@Test
	public void testIsResetWithEqualButDistinctString() {
		assertTrue(c.isReset(new String("reset")));
	}

	@Test
	public void testIsResetWithLiteral() {
		// passa solo perché i letterali sono internati: un test debole
		assertTrue(c.isReset("reset"));
		assertFalse(c.isReset("altro"));
	}

	@Test
	public void testDayNamePartial() {
		assertEquals("lunedi", c.dayName(1));
		assertEquals("domenica", c.dayName(7));
		assertEquals("?", c.dayName(0));
	}

	@Test
	public void testCanChange() {
		assertEquals("si", c.canChange("admin", true, 0));
		assertEquals("no", c.canChange("admin", false, 0));
		assertEquals("no", c.canChange(null, true, 0));
	}

	@Test
	public void testReadStartValue() throws IOException {
		File f = folder.newFile("start.txt");
		Files.writeString(f.toPath(), "42\n");
		assertEquals(42, c.readStartValue(f.getAbsolutePath()));
	}

	@Test
	public void testReadStartValueOfMissingFile() {
		// FileNotFoundException è una IOException: il catch vuoto la nasconde e si ottiene 0
		assertEquals(0, c.readStartValue(new File(folder.getRoot(), "non-esiste.txt").getPath()));
	}

	@Test
	public void testNewTokenIsNotEmpty() {
		assertFalse(c.newToken().isEmpty());
	}
}
