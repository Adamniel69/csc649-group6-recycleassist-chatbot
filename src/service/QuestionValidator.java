package service;

public final class QuestionValidator {
    private static final int MAX_QUESTION_LENGTH = 1000;

    private QuestionValidator() {
    }

    public static String validate(String question) {
        if (question == null || question.trim().isEmpty()) {
            return "Please enter a question.";
        }

        if (question.trim().length() > MAX_QUESTION_LENGTH) {
            return "Your question is too long. Please keep it under 1000 characters.";
        }

        return null;
    }

    public static boolean isValid(String question) {
        return validate(question) == null;
    }
}
