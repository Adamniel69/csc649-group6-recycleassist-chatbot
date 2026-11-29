
package servlet;

import service.FaqService;
import service.ChatbotAiService;
import service.QuestionValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/ChatbotServlet")
public class ChatbotServlet extends HttpServlet {

    private final FaqService faqService = new FaqService();
    private final ChatbotAiService chatbotAiService =
            new ChatbotAiService();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String question = request.getParameter("question");
        HttpSession session = request.getSession();

        String validationError =
                QuestionValidator.validate(question);

        if (validationError != null) {
            session.setAttribute("answer", validationError);

            response.sendRedirect(
                    request.getContextPath() + "/app/chatbot.jsp"
            );
            return;
        }

        @SuppressWarnings("unchecked")
        List<String> conversationHistory =
                (List<String>) session.getAttribute(
                        "conversationHistory"
                );

        if (conversationHistory == null) {
            conversationHistory = new ArrayList<>();
        }

        String historyContext = conversationHistory.isEmpty()
                ? "No previous messages."
                : String.join("\n", conversationHistory);

        try (InputStream datasetStream =
                getServletContext().getResourceAsStream(
                        "/data/recycling_faq.csv")) {

            if (datasetStream == null) {
                throw new IOException(
                        "Could not locate /data/recycling_faq.csv"
                );
            }

            List<FaqService.FaqEntry> faqList =
                    faqService.loadFaqs(datasetStream);

            if (faqList.isEmpty()) {
                throw new IOException(
                        "The FAQ dataset does not contain valid entries."
                );
            }

            String faqAnswer = faqService.findBestAnswer(
                    question,
                    faqList
            );

            String faqContext = faqAnswer == null
                    ? "No matching FAQ information was found."
                    : faqAnswer;

            String answer = chatbotAiService.answerQuestion(
                    question,
                    faqContext,
                    historyContext
            );

            conversationHistory.add("User: " + question);
            conversationHistory.add("Assistant: " + answer);

            // Keep only the latest 20 messages (10 exchanges).
            while (conversationHistory.size() > 20) {
                conversationHistory.remove(0);
            }

            session.setAttribute(
                    "conversationHistory",
                    conversationHistory
            );

            session.setAttribute("answer", answer);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            log("Chatbot request was interrupted", e);

            session.setAttribute(
                    "answer",
                    "The request was interrupted. Please try again."
            );

        } catch (Exception e) {
            log("Chatbot request failed", e);

            session.setAttribute(
                    "answer",
                    "Sorry, the chatbot is temporarily unavailable. "
                    + "Check the server configuration and try again."
            );
        }

        response.sendRedirect(
                request.getContextPath() + "/app/chatbot.jsp"
        );
    }
}
