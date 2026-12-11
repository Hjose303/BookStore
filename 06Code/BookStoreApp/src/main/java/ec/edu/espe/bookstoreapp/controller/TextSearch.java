package ec.edu.espe.bookstoreapp.controller;

import java.text.Normalizer;
import java.util.Locale;


public final class TextSearch {
    private TextSearch() {
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).trim();
    }

    
    public static boolean matches(String query, String... fields) {
        String normalizedQuery = normalize(query);
        if (normalizedQuery.isEmpty()) {
            return true;
        }
        StringBuilder haystack = new StringBuilder();
        for (String field : fields) {
            haystack.append(normalize(field)).append(' ');
        }
        String text = haystack.toString();
        for (String word : normalizedQuery.split("\\s+")) {
            if (!text.contains(word)) {
                return false;
            }
        }
        return true;
    }
}
