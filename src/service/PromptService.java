package service;

public class PromptService {

    public String buildPrompt(
            String question,
            String faqContext,
            String conversationHistory) {

        String safeQuestion = question == null ? "" : question.trim();

        String safeFaqContext = faqContext == null
                ? "No matching FAQ information was found."
                : faqContext.trim();

        String safeHistory = conversationHistory == null
                || conversationHistory.isBlank()
                ? "This is the beginning of the conversation."
                : conversationHistory.trim();

        return "You are a helpful recycling assistant for RecycleAssist.\n\n"
                + "Answer the user's current question clearly and briefly.\n"
                + "Use the FAQ information below when relevant.\n"
                + "Use the conversation history to understand follow-up questions "
                + "and answer questions about previous messages.\n"
                + "If the user asks what their first question was, identify it "
                + "from the conversation history.\n"
                + "Do not invent previous messages or claim to remember information "
                + "that is not in the history.\n"
                + "Do not invent recycling rules or facility details.\n"
                + "If the FAQ does not provide enough information, say so and advise "
                + "the user to check with their local recycling facility or authority.\n\n"
                + "CONVERSATION HISTORY:\n"
                + safeHistory
                + "\n\nFAQ INFORMATION:\n"
                + safeFaqContext
                + "\n\nCURRENT USER QUESTION:\n"
                + safeQuestion;
    }
}
