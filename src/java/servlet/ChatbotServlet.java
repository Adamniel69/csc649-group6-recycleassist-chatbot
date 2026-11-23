package servlet;

import config.GeminiConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/ChatbotServlet")
public class ChatbotServlet extends HttpServlet {
    private static final String MODEL = "gemini-2.5-flash-lite";
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String question = request.getParameter("question");
        HttpSession session = request.getSession();

        if (question == null || question.isBlank()) {
            session.setAttribute("answer", "Please enter a question.");
            response.sendRedirect("chatbot.jsp");
            return;
        }

        try {
            String dataset = loadDataset();
            String prompt = "You are a helpful domain-specific assistant. "
                    + "Use the custom dataset below as your main knowledge source. "
                    + "If the answer is not supported by the dataset, say that you do not have enough information. "
                    + "Do not invent facts. Answer clearly and politely.\n\n"
                    + "CUSTOM DATASET:\n" + dataset
                    + "\n\nUSER QUESTION:\n" + question;

            String answer = callGemini(prompt);
            session.setAttribute("answer", answer);
        } catch (Exception e) {
            log("Chatbot request failed", e);
            session.setAttribute("answer", "Sorry, the chatbot is temporarily unavailable. Check the server configuration and try again.");
        }

        response.sendRedirect("chatbot.jsp");
    }

    private String loadDataset() throws IOException {
        String filePath = getServletContext().getRealPath("/data/dataset.csv");
        if (filePath == null) {
            throw new IOException("Could not locate /data/dataset.csv");
        }

        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            throw new IOException("Dataset file does not exist: " + path);
        }

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.size() <= 1) {
            throw new IOException("Dataset is empty. Add question-answer pairs to dataset.csv.");
        }

        return lines.stream().skip(1)
                .filter(line -> !line.isBlank())
                .collect(Collectors.joining("\n"));
    }

    private String callGemini(String prompt) throws Exception {
        String apiKey = GeminiConfig.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY environment variable is not set.");
        }

        String body = "{\"contents\":[{\"parts\":[{\"text\":\""
                + escapeJson(prompt) + "\"}]}]}";

        HttpRequest apiRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                        + MODEL + ":generateContent?key=" + apiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> apiResponse = httpClient.send(
                apiRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (apiResponse.statusCode() < 200 || apiResponse.statusCode() >= 300) {
            throw new IOException("Gemini API returned HTTP " + apiResponse.statusCode());
        }

        String answer = extractJsonString(apiResponse.body(), "text");
        if (answer == null || answer.isBlank()) {
            throw new IOException("Gemini response did not contain generated text.");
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
                    if (c < 0x20) result.append(String.format("\\u%04x", (int) c));
                    else result.append(c);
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
                            value.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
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
