package gofo;

/** Small checks that stop bad information before it gets in. */
final class Check {
    private Check() { }

    static void that(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    static String text(String value, String what) {
        that(value != null && !value.isBlank(), "The " + what + " can't be empty");
        return value.trim();
    }

    static int positive(int value, String what) {
        that(value > 0, "The " + what + " must be above 0");
        return value;
    }

    static String email(String value) {
        that(value != null && value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"), "This is not a valid email");
        return value;
    }
}
