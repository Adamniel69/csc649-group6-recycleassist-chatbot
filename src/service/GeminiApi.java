package service;

import config.GeminiConfig;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GeminiApi {

    private final HttpClient httpClient;

    public GeminiApi() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
    }

    public String generateContent(String prompt)
            throws IOException, InterruptedException {

        if (prompt == null || prompt.trim().isEmpty()) {
            throw new IllegalArgumentException("Prompt cannot be empty.");
        }

        String apiKey = GeminiConfig.getApiKey();
        String model = GeminiConfig.getModel();

        String requestBody = "{\"contents\":[{\"parts\":[{\"text\":\""
                + escapeJson(prompt)
                + "\"}]}]}";

        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model
                + ":generateContent?key="
                + apiKey;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response;

        try {
            response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
        } catch (IOException exception) {
            throw new IOException(
                    "Could not connect to Gemini. Check the network connection and try again.",
                    exception
            );
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException(buildApiErrorMessage(
                    response.statusCode(),
                    response.body()
            ));
        }

        String answer = extractText(response.body());

        if (answer.isBlank()) {
            throw new IOException(
                    "Gemini returned an empty response. Please try another question."
            );
        }

        return answer;
    }

    private String buildApiErrorMessage(int statusCode, String responseBody) {
        String apiMessage = extractErrorMessage(responseBody);

        switch (statusCode) {
            case 400:
                return "Gemini rejected the request. Check the prompt and request format.";
            case 401:
            case 403:
                return "Gemini authentication failed. Check the API key configuration.";
            case 404:
                return "The configured Gemini model was not found. Check the model name.";
            case 429:
                return "Gemini rate limit reached. Please wait before trying again.";
            case 500:
            case 502:
            case 503:
            case 504:
                return "Gemini is temporarily unavailable. Please try again later.";
            default:
                if (!apiMessage.isBlank()) {
                    return "Gemini request failed with status "
                            + statusCode + ": " + apiMessage;
                }

                return "Gemini request failed with status " + statusCode + ".";
        }
    }

    private String extractErrorMessage(String json) {
        if (json == null || json.isBlank()) {
            return "";
        }

        Pattern pattern = Pattern.compile(
                "\"message\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return unescapeJson(matcher.group(1));
        }

        return "";
    }

    private String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String extractText(String json) throws IOException {
        Pattern pattern = Pattern.compile(
                "\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            if (result.length() > 0) {
                result.append("\n");
            }

            result.append(unescapeJson(matcher.group(1)));
        }

        if (result.length() == 0) {
            throw new IOException(
                    "Could not find text in the Gemini response."
            );
        }

        return result.toString();
    }

    private String unescapeJson(String text) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);

            if (current != '\\' || i + 1 >= text.length()) {
                result.append(current);
                continue;
            }

            char next = text.charAt(++i);

            switch (next) {
                case '"':
                    result.append('"');
                    break;
                case '\\':
                    result.append('\\');
                    break;
                case '/':
                    result.append('/');
                    break;
                case 'b':
                    result.append('\b');
                    break;
                case 'f':
                    result.append('\f');
                    break;
                case 'n':
                    result.append('\n');
                    break;
                case 'r':
                    result.append('\r');
                    break;
                case 't':
                    result.append('\t');
                    break;
                case 'u':
                    if (i + 4 < text.length()) {
                        String hex = text.substring(i + 1, i + 5);

                        try {
                            result.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        } catch (NumberFormatException exception) {
                            result.append("\\u");
                        }
                    } else {
                        result.append("\\u");
                    }
                    break;
                default:
                    result.append(next);
                    break;
            }
        }

        return result.toString();
    }
}
