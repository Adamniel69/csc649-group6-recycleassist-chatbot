package service;

public final class ResponseValidator {

    private ResponseValidator() {
    }

    public static boolean isValid(String response) {
        if (response == null) {
            return false;
        }

        String cleanedResponse = response.trim();

        if (cleanedResponse.isEmpty()) {
            return false;
        }

        if (cleanedResponse.equalsIgnoreCase("null")) {
            return false;
        }

        return true;
    }

    public static String getSafeResponse(String response) {
        if (!isValid(response)) {
            return "Sorry, I could not generate a response. Please try asking again.";
        }

        return response.trim();
    }
}
