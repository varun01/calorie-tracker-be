package com.demo.app.util;

public final class TextSanitizer {

    private static final int MAX_LENGTH = 2000;

    private TextSanitizer() {}

    /**
     * Sanitizes plain-text input before sending to Claude:
     * 1. Strips HTML tags
     * 2. Removes control characters (except normal whitespace)
     * 3. Collapses multiple whitespace sequences into a single space
     * 4. Trims leading/trailing whitespace
     * 5. Truncates to MAX_LENGTH characters
     */
    public static String sanitize(String input) {
        if (input == null) return "";

        String result = input
                .replaceAll("<[^>]*>", "")                     // strip HTML tags
                .replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "")    // remove control chars except \r \n \t
                .replaceAll("[ \\t]+", " ")                     // collapse horizontal whitespace
                .replaceAll("(\\r?\\n){3,}", "\n\n")           // collapse 3+ newlines to 2
                .trim();

        if (result.length() > MAX_LENGTH) {
            result = result.substring(0, MAX_LENGTH);
        }

        return result;
    }
}
