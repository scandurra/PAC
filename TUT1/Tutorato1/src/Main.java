import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// TODO: Auto-generated Javadoc
/**
 * The Class Main.
 */
public class Main {    
    /**
     * The main method.
     *
     * @param args the arguments
     */
    public static void main(String[] args) {
        System.out.println("Start sommatore...");
        if (args.length != 1) {
            System.err.println("Uso: java -jar sommatore.jar <file>");
            System.exit(1);
        }

        Path path = Path.of(args[0]);
        long somma = 0;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                somma += Long.parseLong(line);
            }
        } catch (IOException e) {
            System.err.println("Impossibile leggere " + path + ": " + e.getMessage());
            System.exit(1);
        } catch (NumberFormatException e) {
            System.err.println("Riga non numerica in " + path);
            System.exit(1);
        }

        System.out.println(somma);
    }
}