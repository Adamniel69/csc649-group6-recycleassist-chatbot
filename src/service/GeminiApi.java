
package service;

import config.GeminiConfig;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GeminiApi {

    private static final Logger LOGGER =
            Logger.getLogger(GeminiApi.class.getName());

    private static final int MAX_ATTEMPTS = 3;

    private static final int CONNECT_TIMEOUT = 20;
    private static final int REQUEST_TIMEOUT = 60;

    private static final double TEMPERATURE = 0.7;
    private static final int MAX_OUTPUT_TOKENS = 2048;

    private final HttpClient httpClient;

    public GeminiApi() {

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(CONNECT_TIMEOUT))
                .build();
    }

    // Main method to generate Gemini content
    public String generateContent(String prompt)
            throws IOException, InterruptedException {

        // Validate prompt
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException(
                    "Prompt cannot be empty."
            );
        }

        // Retrieve configuration
        String apiKey = GeminiConfig.getApiKey();
        String model = GeminiConfig.getModel();

        // Validate API key
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Gemini API key is missing. Check your configuration."
            );
        }

        // Validate model
        if (model == null || model.isBlank()) {
            throw new IllegalStateException(
                    "Gemini model is not configured."
            );
        }

        // Build API request
        HttpRequest request = buildRequest(prompt, apiKey, model);

        // Send request with automatic retry
        HttpResponse<String> response =
                sendRequestWithRetry(request);

        // Handle unsuccessful HTTP responses
        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new IOException(
                    buildApiErrorMessage(
                            response.statusCode(),
                            response.body()
                    )
            );
        }

        // Extract generated text
        String answer = extractText(response.body());

        if (answer.isBlank()) {
            throw new IOException(
                    "Gemini returned an empty response. Please try again."
            );
        }

        return answer;
    }

    // Construct Gemini API request
    private HttpRequest buildRequest(
            String prompt,
            String apiKey,
            String model) {

        JsonObject requestBody = new JsonObject();

        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();

        JsonArray parts = new JsonArray();
        JsonObject textPart = new JsonObject();

        textPart.addProperty("text", prompt);

        parts.add(textPart);
        content.add("parts", parts);

        contents.add(content);
        requestBody.add("contents", contents);

        // Configure response generation
        JsonObject generationConfig = new JsonObject();

        generationConfig.addProperty(
                "temperature",
                TEMPERATURE
        );

        generationConfig.addProperty(
                "maxOutputTokens",
                MAX_OUTPUT_TOKENS
        );

        requestBody.add(
                "generationConfig",
                generationConfig
        );

        // Encode API key for URL
        String encodedApiKey = URLEncoder.encode(
                apiKey,
                StandardCharsets.UTF_8
        );

        String endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/"
                + model
                + ":generateContent?key="
                + encodedApiKey;

        return HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(REQUEST_TIMEOUT))
                .header("Content-Type", "application/json")
                .POST(
                        HttpRequest.BodyPublishers.ofString(
                                requestBody.toString()
                        )
                )
                .build();
    }

    // Send request with automatic retry
    private HttpResponse<String> sendRequestWithRetry(
            HttpRequest request)
            throws IOException, InterruptedException {

        IOException lastException = null;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {

            HttpResponse<String> response;

            try {

                response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

            } catch (IOException exception) {

                lastException = exception;

                if (attempt == MAX_ATTEMPTS) {
                    break;
                }

                LOGGER.log(
                        Level.WARNING,
                        "Gemini connection failed. Attempt "
                                + attempt + " of " + MAX_ATTEMPTS,
                        exception
                );

                waitBeforeRetry(attempt, null);
                continue;
            }

            int statusCode = response.statusCode();

            // Return successful response
            if (statusCode >= 200 && statusCode < 300) {
                return response;
            }

            // Retry only temporary server/rate-limit errors
            if (!isRetryableStatus(statusCode)) {
                return response;
            }

            if (attempt == MAX_ATTEMPTS) {
                return response;
            }

            LOGGER.warning(
                    "Gemini returned HTTP " + statusCode
                            + ". Retrying attempt "
                            + (attempt + 1) + " of " + MAX_ATTEMPTS
            );

            waitBeforeRetry(
                    attempt,
                    response.headers()
                            .firstValue("Retry-After")
                            .orElse(null)
            );
        }

        throw new IOException(
                "Could not connect to Gemini after "
                        + MAX_ATTEMPTS + " attempts.",
                lastException
        );
    }

    // Determine whether an HTTP status can be retried
    private boolean isRetryableStatus(int statusCode) {

        return statusCode == 429
                || statusCode == 500
                || statusCode == 502
                || statusCode == 503
                || statusCode == 504;
    }

    // Wait before retrying a failed request
    private void waitBeforeRetry(
            int attempt,
            String retryAfter)
            throws InterruptedException {

        long waitSeconds;

        try {

            if (retryAfter != null) {
                waitSeconds = Long.parseLong(retryAfter);
            } else {
                waitSeconds = (long) Math.pow(2, attempt);
            }

        } catch (NumberFormatException exception) {

            waitSeconds = (long) Math.pow(2, attempt);
        }

        // Prevent excessively long waits
        waitSeconds = Math.min(waitSeconds, 30);

        TimeUnit.SECONDS.sleep(waitSeconds);
    }

    // Build readable API error messages
    private String buildApiErrorMessage(
            int statusCode,
            String responseBody) {

        String apiMessage = extractErrorMessage(responseBody);

        switch (statusCode) {

            case 400:
                return "Gemini rejected the request. "
                        + getOptionalApiMessage(apiMessage);

            case 401:
            case 403:
                return "Gemini authentication failed. "
                        + "Check the API key configuration.";

            case 404:
                return "The configured Gemini model was not found. "
                        + "Check the model name.";

            case 429:
                return "Gemini rate limit reached. "
                        + "Please wait before trying again.";

            case 500:
            case 502:
            case 503:
            case 504:
                return "Gemini is temporarily unavailable. "
                        + "Please try again later.";

            default:
                return "Gemini request failed with status "
                        + statusCode + ". "
                        + getOptionalApiMessage(apiMessage);
        }
    }

    // Extract error message from JSON
    private String extractErrorMessage(String json) {

        try {

            JsonObject root = JsonParser.parseString(json)
                    .getAsJsonObject();

            if (root.has("error")) {

                JsonObject error = root.getAsJsonObject("error");

                if (error.has("message")) {
                    return error.get("message").getAsString();
                }
            }

        } catch (Exception exception) {

            LOGGER.fine(
                    "Could not parse Gemini error response."
            );
        }

        return "";
    }

    // Add API details when available
    private String getOptionalApiMessage(String message) {

        if (message == null || message.isBlank()) {
            return "";
        }

        return "Details: " + message;
    }

    // Extract generated text from Gemini JSON response
    private String extractText(String json) throws IOException {

        try {

            JsonObject root = JsonParser.parseString(json)
                    .getAsJsonObject();

            // Check whether Gemini blocked the prompt
            if (root.has("promptFeedback")) {

                JsonObject feedback =
                        root.getAsJsonObject("promptFeedback");

                if (feedback.has("blockReason")) {

                    String reason = feedback
                            .get("blockReason")
                            .getAsString();

                    throw new IOException(
                            "Gemini blocked the prompt. Reason: "
                                    + reason
                    );
                }
            }

            // Check candidates
            if (!root.has("candidates")) {

                throw new IOException(
                        "Gemini response does not contain candidates."
                );
            }

            JsonArray candidates = root.getAsJsonArray(
                    "candidates"
            );

            if (candidates == null || candidates.isEmpty()) {

                throw new IOException(
                        "Gemini did not generate a response."
                );
            }

            JsonObject candidate = candidates.get(0)
                    .getAsJsonObject();

            // Check candidate content
            if (!candidate.has("content")) {

                throw new IOException(
                        "Gemini response does not contain content."
                );
            }

            JsonObject content = candidate.getAsJsonObject(
                    "content"
            );

            if (!content.has("parts")) {

                throw new IOException(
                        "Gemini response does not contain text parts."
                );
            }

            JsonArray parts = content.getAsJsonArray("parts");

            StringBuilder result = new StringBuilder();

            // Collect all generated text parts
            for (JsonElement element : parts) {

                JsonObject part = element.getAsJsonObject();

                if (part.has("text")) {

                    if (result.length() > 0) {
                        result.append("\n");
                    }

                    result.append(
                            part.get("text").getAsString()
                    );
                }
            }

            if (result.toString().isBlank()) {

                throw new IOException(
                        "Gemini returned an empty text response."
                );
            }

            return result.toString();

        } catch (IOException exception) {

            throw exception;

        } catch (Exception exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Failed to parse Gemini response.",
                    exception
            );

            throw new IOException(
                    "Could not process the Gemini response.",
                    exception
            );
        }
    }
}
