package config;

public final class GeminiConfig {
    private GeminiConfig() {}

    public static String getApiKey() {
        return System.getenv("GEMINI_API_KEY");
    }
}
