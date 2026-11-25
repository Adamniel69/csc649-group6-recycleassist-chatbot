package service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    public String findBestAnswer(String userQuestion, List<FaqEntry> faqList) {
        if (userQuestion == null || userQuestion.trim().isEmpty()
                || faqList == null || faqList.isEmpty()) {
            return null;
        }

        Set<String> userWords = getKeywords(userQuestion);

        if (userWords.isEmpty()) {
            return null;
        }

        FaqEntry bestMatch = null;
        double highestScore = 0;

        for (FaqEntry entry : faqList) {
            Set<String> faqWords = getKeywords(entry.getQuestion());

            if (faqWords.isEmpty()) {
                continue;
            }

            int matchingWords = 0;

            for (String word : userWords) {
                if (faqWords.contains(word)) {
                    matchingWords++;
                }
            }

            double score = (double) matchingWords / userWords.size();

            if (score > highestScore) {
                highestScore = score;
                bestMatch = entry;
            }
        }

        if (highestScore < 0.30 || bestMatch == null) {
            return null;
        }

        return bestMatch.getAnswer();
    }

    private Set<String> getKeywords(String text) {
        Set<String> words = new HashSet<>();

        String[] tokens = text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .split("\\s+");

        List<String> ignoredWords = Arrays.asList(
                "a", "an", "the", "is", "are", "was", "were",
                "what", "how", "why", "when", "where", "which",
                "can", "could", "should", "would", "do", "does",
                "did", "i", "we", "you", "they", "it", "my",
                "your", "me", "to", "of", "in", "on", "for",
                "and", "or", "with", "be", "about"
        );

        for (String token : tokens) {
            if (token.length() > 1 && !ignoredWords.contains(token)) {
                words.add(token);
            }
        }

        return words;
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
