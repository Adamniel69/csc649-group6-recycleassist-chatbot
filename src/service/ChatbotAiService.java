package service;

import java.io.IOException;

public class ChatbotAiService {

    private final GeminiApi geminiApi;
    private final PromptService promptService;

    public ChatbotAiService() {
        this.geminiApi = new GeminiApi();
        this.promptService = new PromptService();
    }

    public String answerQuestion(
            String question,
            String faqContext,
            String conversationHistory)
            throws IOException, InterruptedException {

        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty."
            );
        }

        String prompt = promptService.buildPrompt(
                question,
                faqContext,
                conversationHistory
        );

        return geminiApi.generateContent(prompt);
    }
}
