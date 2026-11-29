package config;

public final class GeminiConfig {

    private static final String MODEL = "gemini-3.5-flash-lite";

    private GeminiConfig() {
    }

    public static String getApiKey() {
        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY environment variable is not set."
            );
        }

        return apiKey;
    }

    public static String getModel() {
        return MODEL;
    }
}
