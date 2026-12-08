package tutorato3.util;

public final class Validator {

    private Validator() {
    }

    public static void checkName(String name) {
        if (StringUtils.isBlank(name)) {
            throw new IllegalArgumentException("Nome vuoto");
        }
        if (name.length() > 30) {
            throw new IllegalArgumentException("Nome troppo lungo");
        }
    }

    public static void checkOwner(String owner) {
        if (StringUtils.isBlank(owner)) {
            throw new IllegalArgumentException("Proprietario vuoto");
        }
    }

    public static int checkId(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Id non valido: " + text);
        }
    }
}
