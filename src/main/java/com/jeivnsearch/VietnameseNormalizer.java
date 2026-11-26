package com.jeivnsearch;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Normalizes Vietnamese text by stripping combining diacritical marks and mapping đ/Đ to d/D.
 */
public final class VietnameseNormalizer {
    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    private VietnameseNormalizer() {
    }

    /**
     * Removes Vietnamese accents and diacritical marks while preserving original casing and non-accented characters.
     */
    public static String removeAccents(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        if (isAscii(input)) {
            return input;
        }

        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        return DIACRITICS.matcher(normalized)
                .replaceAll("")
                .replace('đ', 'd')
                .replace('Đ', 'D');
    }

    private static boolean isAscii(String input) {
        for (int i = 0; i < input.length(); i++) {
            if (input.charAt(i) >= 0x80) {
                return false;
            }
        }
        return true;
    }
}
