package com.budgetbuddy.csvimport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds transaction lines in the text of a bank statement (#15). A line counts
 * as a transaction when it starts with a date and ends with an amount, e.g.
 * <pre>
 * 03.12.2026  BILLA DANKT 1234         -23,40
 * 03.12.2026 04.12.2026 Gehalt Dezember   1.250,00 +
 * 05.12.26    Miete                        450,00-
 * 07.12.      Spar Filiale 1234             12,90 S
 * 08.12.2026  Kino                          12,50   1.719,70
 * </pre>
 * An optional second date (value date) is skipped. A trailing "-" or "S" (Soll)
 * marks an expense, a trailing "+" or "H" (Haben) income. Without a sign the
 * amount is taken as it is. When a line ends with two amounts, the second one is
 * the running balance and is ignored. A date without year ("07.12.") gets the
 * year of the statement. Up to two following text lines that are not a new
 * transaction (e.g. the purpose of a transfer) are added to the description.
 * Each result row is [date, description, amount].
 */
final class PdfStatementParser {

    private static final String DATE = "\\d{1,2}\\.\\d{1,2}\\.(?:\\d{4}|\\d{2})?";
    private static final String AMOUNT = "[+-]?\\s?(?:\\d{1,3}(?:[.\\s]\\d{3})+|\\d+),\\d{2}";
    private static final String SIGN = "(?:\\s*(?:EUR|€))?(?:\\s*([+\\-SH]))?(?:\\s*(?:EUR|€))?";
    private static final Pattern LINE = Pattern.compile(
            "^\\s*(" + DATE + ")\\s+(?:" + DATE + "\\s+)?(.+?)\\s+(" + AMOUNT + ")" + SIGN
                    + "(?:\\s+" + AMOUNT + "(?:\\s*(?:EUR|€))?(?:\\s*[+\\-SH])?)?\\s*$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern STARTS_WITH_DATE = Pattern.compile("^\\s*\\d{1,2}\\.\\d{1,2}\\.");
    private static final Pattern YEAR = Pattern.compile("\\b(20\\d{2})\\b");
    private static final Pattern ONLY_AMOUNTS = Pattern.compile("^[\\s\\d.,+\\-€SH]*(EUR)?[\\s\\d.,+\\-€SH]*$",
            Pattern.CASE_INSENSITIVE);
    /** Lines with these words are page or balance information, never part of a description. */
    private static final List<String> STOP_WORDS = List.of(
            "kontostand", "saldo", "übertrag", "seite", "summe", "iban", "bic", "auszug", "alter stand",
            "neuer stand", "gesamt", "zinsen", "umsätze", "buchungsdatum", "valuta", "betrag"
    );
    private static final int MAX_CONTINUATION_LINES = 2;

    private PdfStatementParser() {
    }

    static List<List<String>> parse(String text) {
        String year = statementYear(text);
        List<List<String>> rows = new ArrayList<>();
        StringBuilder description = null;
        String date = null;
        String amount = null;
        int continuation = 0;

        for (String line : text.split("\\R")) {
            Matcher matcher = LINE.matcher(line);
            if (matcher.matches()) {
                if (description != null) {
                    rows.add(List.of(date, description.toString(), amount));
                }
                date = withYear(matcher.group(1), year);
                description = new StringBuilder(clean(matcher.group(2)));
                amount = signedAmount(matcher.group(3), matcher.group(4));
                continuation = 0;
            } else if (description != null) {
                if (continuation < MAX_CONTINUATION_LINES && isContinuation(line)) {
                    description.append(' ').append(clean(line));
                    continuation++;
                } else {
                    // The description ends at the first line that does not belong to it.
                    continuation = MAX_CONTINUATION_LINES;
                }
            }
        }
        if (description != null) {
            rows.add(List.of(date, description.toString(), amount));
        }
        return rows;
    }

    private static boolean isContinuation(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty() || STARTS_WITH_DATE.matcher(trimmed).find() || ONLY_AMOUNTS.matcher(trimmed).matches()) {
            return false;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        return STOP_WORDS.stream().noneMatch(lower::contains);
    }

    /** The first year 20xx in the statement, otherwise the current year. */
    private static String statementYear(String text) {
        Matcher matcher = YEAR.matcher(text);
        return matcher.find() ? matcher.group(1) : String.valueOf(LocalDate.now().getYear());
    }

    private static String withYear(String date, String year) {
        return date.endsWith(".") ? date + year : date;
    }

    private static String clean(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }

    private static String signedAmount(String amount, String suffix) {
        String value = amount.replace(" ", "");
        if (suffix == null) {
            return value;
        }
        String unsigned = value.replaceFirst("^[+-]", "");
        return switch (suffix.toUpperCase(Locale.ROOT)) {
            case "-", "S" -> "-" + unsigned;
            default -> unsigned;
        };
    }
}
