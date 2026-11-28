package service;

public final class InputNormalizer {

    private InputNormalizer() {
    }

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }

        String normalized = input.trim();

        normalized = normalized.replaceAll("\\s+", " ");

        return normalized;
    }

    public static boolean isEmpty(String input) {
        return normalize(input).isEmpty();
    }
}
