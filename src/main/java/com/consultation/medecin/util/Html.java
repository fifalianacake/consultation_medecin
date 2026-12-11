package com.consultation.medecin.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Html {
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private Html() {
    }

    public static String dateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DISPLAY);
    }

    public static String inputDateTime(LocalDateTime value) {
        return value == null ? "" : value.format(INPUT);
    }

    public static String selected(Integer a, Integer b) {
        return a != null && a.equals(b) ? "selected" : "";
    }

    public static String esc(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        StringBuilder out = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                case '\'' -> out.append("&#39;");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
