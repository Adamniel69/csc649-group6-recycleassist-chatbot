package service;

import config.GeminiConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class GeminiApi {

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String generateContent(String prompt) throws Exception {

        String apiKey = GeminiConfig.getApiKey();

        String body = "{\"contents\":[{\"parts\":[{\"text\":\""
                + escapeJson(prompt) + "\"}]}]}";

        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + GeminiConfig.getModel()
                + ":generateContent?key=" + apiKey;

        HttpRequest apiRequest = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> apiResponse = httpClient.send(
                apiRequest,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        if (apiResponse.statusCode() < 200
                || apiResponse.statusCode() >= 300) {
            throw new IOException(
                    "Gemini API returned HTTP " + apiResponse.statusCode()
            );
        }

        String answer = extractJsonString(apiResponse.body(), "text");

        if (answer == null || answer.isBlank()) {
            throw new IOException(
                    "Gemini response did not contain generated text."
            );
        }

        return answer;
    }

    private String escapeJson(String value) {
        StringBuilder result = new StringBuilder();

        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (c < 0x20) {
                        result.append(String.format("\\u%04x", (int) c));
                    } else {
                        result.append(c);
                    }
                }
            }
        }

        return result.toString();
    }

    private String extractJsonString(String json, String key) {
        String marker = "\"" + key + "\"";
        int keyIndex = json.indexOf(marker);

        if (keyIndex < 0) return null;

        int colon = json.indexOf(':', keyIndex + marker.length());

        if (colon < 0) return null;

        int start = json.indexOf('"', colon + 1);

        if (start < 0) return null;

        StringBuilder value = new StringBuilder();
        boolean escaped = false;

        for (int i = start + 1; i < json.length(); i++) {
            char c = json.charAt(i);

            if (escaped) {
                switch (c) {
                    case 'n' -> value.append('\n');
                    case 'r' -> value.append('\r');
                    case 't' -> value.append('\t');
                    case 'b' -> value.append('\b');
                    case 'f' -> value.append('\f');
                    case '"' -> value.append('"');
                    case '\\' -> value.append('\\');
                    case '/' -> value.append('/');
                    case 'u' -> {
                        if (i + 4 < json.length()) {
                            value.append((char) Integer.parseInt(
                                    json.substring(i + 1, i + 5), 16
                            ));
                            i += 4;
                        }
                    }
                    default -> value.append(c);
                }

                escaped = false;

            } else if (c == '\\') {
                escaped = true;

            } else if (c == '"') {
                return value.toString();

            } else {
                value.append(c);
            }
        }

        return null;
    }
}
