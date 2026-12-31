package com.remotiex.clinicos.service.ex.util;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

/**
 * Builds a CSV file for Excel: the mark at the start makes Excel read Arabic as UTF-8, and text that Excel would run
 * as a formula gets an apostrophe in front. Patients and receptionists type some of this text.
 */
public final class CsvEx {

    private static final String UTF8_MARK = "\uFEFF";
    private static final String FORMULA_STARTS = "=+-@\t\r\n＝＋－＠";

    private final StringBuilder content = new StringBuilder(UTF8_MARK);

    /** Numbers are written as numbers. Everything else is text, and null is an empty cell. */
    public CsvEx row(Object... cells) {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                content.append(',');
            }
            content.append(cell(cells[i]));
        }
        content.append("\r\n");
        return this;
    }

    public byte[] toBytes() {
        return content.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String cell(Object value) {
        return switch (value) {
            case null -> "";
            case BigDecimal amount -> amount.toPlainString();
            case Number number -> number.toString();
            default -> text(value.toString());
        };
    }

    private static String text(String value) {
        String start = value.stripLeading();
        boolean formula =
            !value.isEmpty() &&
            (FORMULA_STARTS.indexOf(value.charAt(0)) >= 0 || (!start.isEmpty() && FORMULA_STARTS.indexOf(start.charAt(0)) >= 0));
        String safe = formula ? "'" + value : value;
        boolean quote = safe.chars().anyMatch(c -> c == ',' || c == '"' || c == '\n' || c == '\r' || c == ';' || c == '\t');
        return quote ? '"' + safe.replace("\"", "\"\"") + '"' : safe;
    }

    /** {@code 201055500903} as {@code 0105 550 0903}. The spaces stop Excel from dropping the 0 or rounding the number. */
    public static String phone(String stored) {
        if (stored == null || !stored.matches("20\\d{10}")) {
            return stored;
        }
        return "0" + stored.substring(2, 5) + " " + stored.substring(5, 8) + " " + stored.substring(8);
    }
}
