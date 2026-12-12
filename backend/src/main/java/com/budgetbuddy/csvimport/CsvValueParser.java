package com.budgetbuddy.csvimport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Reads dates and amounts in the formats German banks and spreadsheets use.
 */
final class CsvValueParser {

    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("d.M.uuuu"),
            DateTimeFormatter.ofPattern("d.M.uu"),
            DateTimeFormatter.ofPattern("d/M/uuuu")
    );

    private CsvValueParser() {
    }

    /** Accepts 2026-12-24, 24.12.2026, 24.12.26 and 24/12/2026. */
    static Optional<LocalDate> parseDate(String value) {
        String text = value == null ? "" : value.trim();
        for (DateTimeFormatter format : DATE_FORMATS) {
            try {
                return Optional.of(LocalDate.parse(text, format));
            } catch (DateTimeParseException ignored) {
                // try the next format
            }
        }
        return Optional.empty();
    }

    /**
     * Accepts "-1.234,56", "1234.56", "12,50 €", "EUR 12.50" and a trailing
     * minus ("12,50-"). When both "." and "," appear, the last one is the
     * decimal separator; a single "," is a decimal comma.
     */
    static Optional<BigDecimal> parseAmount(String value) {
        String text = value == null ? "" : value.trim()
                .replace("€", "")
                .replace("EUR", "")
                .replace("eur", "")
                .replace(" ", "")
                .replace(" ", "");
        boolean negative = false;
        if (text.endsWith("-")) {
            negative = true;
            text = text.substring(0, text.length() - 1);
        }
        if (text.startsWith("+")) {
            text = text.substring(1);
        } else if (text.startsWith("-")) {
            negative = !negative;
            text = text.substring(1);
        }
        int lastComma = text.lastIndexOf(',');
        int lastDot = text.lastIndexOf('.');
        if (lastComma > lastDot) {
            text = text.replace(".", "").replace(',', '.');
        } else if (lastComma >= 0) {
            text = text.replace(",", "");
        }
        if (!text.matches("\\d+(\\.\\d+)?")) {
            return Optional.empty();
        }
        BigDecimal amount = new BigDecimal(text);
        return Optional.of(negative ? amount.negate() : amount);
    }

    /** Returns true for income, false for expense, empty for an unknown word. */
    static Optional<Boolean> parseIncome(String value) {
        String text = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        return switch (text) {
            case "einnahme", "income", "gutschrift", "haben", "credit", "h", "+" -> Optional.of(true);
            case "ausgabe", "expense", "lastschrift", "soll", "debit", "s", "-" -> Optional.of(false);
            default -> Optional.empty();
        };
    }
}
