package tutorato3.ui;

public class Main {

    public static void main(String[] args) {
        ConsoleMenu menu = new ConsoleMenu();
        String[] script = {
            "help",
            "new visite marco simple",
            "new tornello anna bounded",
            "new giri luca cyclic",
            "inc 1", "inc 1", "inc 2", "dec 3", "dec 3",
            "inc 9",
            "list",
            "report",
            "export csv",
            "export json",
            "export html",
            "quit"
        };
        for (String line : script) {
            if (!menu.execute(line)) {
                break;
            }
        }
    }
}
