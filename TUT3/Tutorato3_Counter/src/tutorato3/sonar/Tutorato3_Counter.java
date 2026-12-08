package tutorato3.sonar;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Classe di esempio per l'analisi statica (SonarQube for IDE).
 * Contiene volutamente difetti: NON usare come modello.
 */
public class Tutorato3_Counter {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/tutorato";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "admin123";

    public int count;
    private int max = 100;
    private List<String> history = new ArrayList<>();
    private String unused = "non usato";

    public Tutorato3_Counter() {
        this.count = 0;
    }

    // ---- Contatore (codice duplicato) ----

    public int inc() {
        if (count < max) {
            count = count + 1;
            history.add("inc");
            System.out.println("Nuovo valore: " + count);
        }
        return count;
    }

    public int dec() {
        if (count > 0) {
            count = count - 1;
            history.add("dec");
            System.out.println("Nuovo valore: " + count);
        }
        return count;
    }

    public void reset() {
        count = 0;
        history.add("reset");
        System.out.println("Nuovo valore: " + count);
    }

    // ---- Null e confronti ----

    public String describe(String name) {
        if (name == null) {
            System.out.println("nome nullo");
        }
        return name.trim();
    }

    public boolean isReset(String command) {
        return command == "reset";
    }

    // ---- Complessità ciclomatica alta, cognitiva bassa ----

    public String dayName(int day) {
        switch (day) {
            case 1:
                return "lunedi";
            case 2:
                return "martedi";
            case 3:
                return "mercoledi";
            case 4:
                return "giovedi";
            case 5:
                return "venerdi";
            case 6:
                return "sabato";
            case 7:
                return "domenica";
            default:
                return "?";
        }
    }

    // ---- Complessità cognitiva alta (if annidati) ----

    public String canChange(String role, boolean active, int value) {
        String result = "no";
        if (role != null) {
            if (active) {
                if (role.equals("admin")) {
                    if (value >= 0) {
                        result = "si";
                    }
                }
            }
        }
        return result;
    }

    // ---- Risorse e eccezioni ----

    public int readStartValue(String path) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(path));
            String line = reader.readLine();
            return Integer.parseInt(line);
        } catch (IOException e) {
        }
        return 0;
    }

    // ---- Sicurezza ----

    public int findByUser(String user) throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(
                "SELECT value FROM counters WHERE owner = '" + user + "'");
        int value = rs.next() ? rs.getInt(1) : 0;
        conn.close();
        return value;
    }

    public String newToken() {
        Random random = new Random();
        return Long.toHexString(random.nextLong());
    }

    // ---- Codice morto e residui ----

    private void oldMethod() {
        // count = count * 2;
        // history.clear();
    }

    // TODO sistemare

    public static void main(String[] args) {
        Tutorato3_Counter c = new Tutorato3_Counter();
        c.inc();
        c.inc();
        c.dec();
        System.out.println(c.describe("  prova  "));
        System.out.println(c.dayName(3));
    }
}
