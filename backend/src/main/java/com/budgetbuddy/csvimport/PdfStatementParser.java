package com.budgetbuddy.csvimport;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds transaction lines in the text of a bank statement (#15). A line counts
 * as a transaction when it starts with a date and ends with an amount, e.g.
 * <pre>
 * 03.12.2026  BILLA DANKT 1234         -23,40
 * 03.12.2026 04.12.2026 Gehalt Dezember   1.250,00 +
 * 05.12.26    Miete                        450,00-
 * </pre>
 * An optional second date (value date) is skipped. A trailing "-" or "S" (Soll)
 * marks an expense, a trailing "+" or "H" (Haben) income. Without a sign the
 * amount is taken as it is. Each result row is [date, description, amount].
 */
final class PdfStatementParser {

    private static final String DATE = "\\d{1,2}\\.\\d{1,2}\\.(?:\\d{4}|\\d{2})";
    private static final String AMOUNT = "[+-]?\\s?(?:\\d{1,3}(?:[.\\s]\\d{3})+|\\d+)(?:,\\d{2})";
    private static final Pattern LINE = Pattern.compile(
            "^\\s*(" + DATE + ")\\s+(?:" + DATE + "\\s+)?(.+?)\\s+(" + AMOUNT + ")\\s*(?:EUR|€)?\\s*([+\\-SH])?\\s*$",
            Pattern.CASE_INSENSITIVE
    );

    private PdfStatementParser() {
    }

    static List<List<String>> parse(String text) {
        List<List<String>> rows = new ArrayList<>();
        for (String line : text.split("\\R")) {
            Matcher matcher = LINE.matcher(line);
            if (!matcher.matches()) {
                continue;
            }
            String description = matcher.group(2).trim().replaceAll("\\s+", " ");
            rows.add(List.of(matcher.group(1), description, signedAmount(matcher.group(3), matcher.group(4))));
        }
        return rows;
    }

    private static String signedAmount(String amount, String suffix) {
        String value = amount.replace(" ", "");
        if (suffix == null) {
            return value;
        }
        String unsigned = value.replaceFirst("^[+-]", "");
        return switch (suffix.toUpperCase()) {
            case "-", "S" -> "-" + unsigned;
            default -> unsigned;
        };
    }
}
