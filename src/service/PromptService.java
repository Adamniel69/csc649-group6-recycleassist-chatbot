package service;

public class PromptService {

    public String buildPrompt(String question, String faqContext) {
        String safeQuestion = question == null ? "" : question.trim();
        String safeFaqContext = faqContext == null
                ? "No matching FAQ information was found."
                : faqContext.trim();

        return "You are a recycling assistant for the RecycleAssist application.\n\n"
                + "Answer the user's question clearly and briefly.\n"
                + "Use the FAQ information below when it is relevant.\n"
                + "Do not invent recycling rules, facility details, or accepted materials.\n"
                + "If the FAQ does not provide enough information, say so and advise the user "
                + "to check with their local recycling facility or authority.\n"
                + "A predicted waste category does not guarantee that an item is recyclable "
                + "or accepted by a particular facility.\n\n"
                + "FAQ information:\n"
                + safeFaqContext
                + "\n\nUser question:\n"
                + safeQuestion;
    }
}
