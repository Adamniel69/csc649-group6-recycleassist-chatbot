package servlet;

import service.GeminiApi;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/ChatbotServlet")
public class ChatbotServlet extends HttpServlet {

    private final GeminiApi geminiApi = new GeminiApi();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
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

            String prompt = "You are a helpful recycling assistant. "
                    + "Use the custom dataset below as your main knowledge source. "
                    + "If the answer is not supported by the dataset, say that "
                    + "you do not have enough information. "
                    + "Do not invent facts. Answer clearly and politely.\n\n"
                    + "CUSTOM DATASET:\n" + dataset
                    + "\n\nUSER QUESTION:\n" + question;

            String answer = geminiApi.generateContent(prompt);

            session.setAttribute("answer", answer);

        } catch (Exception e) {
            log("Chatbot request failed", e);

            session.setAttribute("answer",
                    "Sorry, the chatbot is temporarily unavailable. "
                    + "Check the server configuration and try again.");
        }

        response.sendRedirect("chatbot.jsp");
    }

    private String loadDataset() throws IOException {

        String filePath = getServletContext()
                .getRealPath("/data/recycling_faq.csv");

        if (filePath == null) {
            throw new IOException(
                    "Could not locate /data/recycling_faq.csv"
            );
        }

        Path path = Path.of(filePath);

        if (!Files.exists(path)) {
            throw new IOException(
                    "Dataset file does not exist: " + path
            );
        }

        List<String> lines = Files.readAllLines(
                path, StandardCharsets.UTF_8
        );

        if (lines.size() <= 1) {
            throw new IOException(
                    "Dataset is empty. Add question-answer pairs."
            );
        }

        return lines.stream()
                .skip(1)
                .filter(line -> !line.isBlank())
                .collect(Collectors.joining("\n"));
    }
}
