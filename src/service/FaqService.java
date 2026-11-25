package service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FaqService {

    public List<FaqEntry> loadFaqs(InputStream inputStream) throws IOException {
        List<FaqEntry> faqList = new ArrayList<>();

        if (inputStream == null) {
            throw new IOException("FAQ dataset could not be found.");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> columns = parseCsvLine(line);

                if (columns.size() < 3) {
                    continue;
                }

                String question = columns.get(1).trim();
                String answer = columns.get(2).trim();

                if (!question.isEmpty() && !answer.isEmpty()) {
                    faqList.add(new FaqEntry(question, answer));
                }
            }
        }

        return faqList;
    }

    private List<String> parseCsvLine(String line) {
        List<String> columns = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);

            if (current == '"') {
                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (current == ',' && !insideQuotes) {
                columns.add(value.toString());
                value.setLength(0);
            } else {
                value.append(current);
            }
        }

        columns.add(value.toString());
        return columns;
    }

    public static class FaqEntry {

        private final String question;
        private final String answer;

        public FaqEntry(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }

        public String getQuestion() {
            return question;
        }

        public String getAnswer() {
            return answer;
        }
    }
}
