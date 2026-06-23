package br.com.beatconnect.util;

import java.text.Normalizer;

public final class TextSanitizer {
    private TextSanitizer() { }

    public static String clean(String value) {
        if (value == null) return null;
        return Normalizer.normalize(value, Normalizer.Form.NFKC)
                .replaceAll("[\\p{Cc}&&[^\\r\\n\\t]]", "")
                .trim();
    }

    public static String lower(String value) {
        String cleaned = clean(value);
        return cleaned == null ? null : cleaned.toLowerCase(java.util.Locale.ROOT);
    }
}
