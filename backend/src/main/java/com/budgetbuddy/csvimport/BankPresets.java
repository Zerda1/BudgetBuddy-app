package com.budgetbuddy.csvimport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Recognises the unchanged CSV exports of Bank Austria and Raiffeisen (Mein ELBA)
 * and maps their columns, so the column assignment can be skipped.
 */
final class BankPresets {

    static final String BANK_AUSTRIA = "Bank Austria";
    static final String RAIFFEISEN = "Raiffeisen";
    static final String DESCRIPTION_COLUMN = "Beschreibung";
    static final int MAX_DESCRIPTION = 160;

    private static final List<String> RAIFFEISEN_COLUMNS =
            List.of("Buchungsdatum", "Buchungstext", "Valutadatum", "Betrag", "Währung", "Zeitstempel");
    private static final Pattern DATE = Pattern.compile("\\d{2}\\.\\d{2}\\.\\d{4}");
    private static final Pattern CURRENCY = Pattern.compile("[A-Z]{3}");
    private static final Pattern TIMESTAMP =
            Pattern.compile("\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2}:\\d{2}:\\d{3}");

    /** A recognised export: bank name, columns, data rows, column mapping and line number of the first row. */
    record Preset(String bank, List<String> columns, List<List<String>> rows, ColumnMapping mapping,
                  int firstLine) {
    }

    private BankPresets() {
    }

    static Optional<Preset> detect(List<List<String>> lines) {
        if (lines.isEmpty()) {
            return Optional.empty();
        }
        List<String> first = lines.get(0);
        if (isBankAustriaHeader(first)) {
            return Optional.of(bankAustria(first, lines.subList(1, lines.size())));
        }
        if (isRaiffeisenRow(first)) {
            return Optional.of(raiffeisen(lines));
        }
        return Optional.empty();
    }

    private static boolean isBankAustriaHeader(List<String> header) {
        return header.size() >= 16
                && header.subList(0, 4).equals(List.of("EZ", "Buchungsdatum", "Valutadatum", "Buchungstext"))
                && header.contains("Betrag")
                && header.contains("Empfängername")
                && header.contains("Auftraggebername");
    }

    private static boolean isRaiffeisenRow(List<String> row) {
        return row.size() == 6
                && DATE.matcher(row.get(0).trim()).matches()
                && DATE.matcher(row.get(2).trim()).matches()
                && CsvValueParser.parseAmount(row.get(3)).isPresent()
                && CURRENCY.matcher(row.get(4).trim()).matches()
                && TIMESTAMP.matcher(row.get(5).trim()).matches();
    }

    /** Description: recipient or payer name if present, otherwise the booking text. */
    private static Preset bankAustria(List<String> header, List<List<String>> data) {
        int date = header.indexOf("Buchungsdatum");
        int amount = header.indexOf("Betrag");
        int text = header.indexOf("Buchungstext");
        int recipient = header.indexOf("Empfängername");
        int payer = header.indexOf("Auftraggebername");

        List<String> columns = withDescriptionColumn(header);
        List<List<String>> rows = new ArrayList<>();
        for (List<String> row : data) {
            String description = firstNonBlank(cell(row, recipient), cell(row, payer), cell(row, text));
            rows.add(withDescription(row, header.size(), description));
        }
        return new Preset(BANK_AUSTRIA, columns, rows,
                new ColumnMapping(date, columns.size() - 1, amount, null, null), 2);
    }

    /** The file has no header line, so every line is a transaction. */
    private static Preset raiffeisen(List<List<String>> lines) {
        List<String> columns = withDescriptionColumn(RAIFFEISEN_COLUMNS);
        List<List<String>> rows = new ArrayList<>();
        for (List<String> row : lines) {
            rows.add(withDescription(row, RAIFFEISEN_COLUMNS.size(), cell(row, 1)));
        }
        return new Preset(RAIFFEISEN, columns, rows,
                new ColumnMapping(0, columns.size() - 1, 3, null, null), 1);
    }

    private static List<String> withDescriptionColumn(List<String> header) {
        List<String> columns = new ArrayList<>();
        for (int i = 0; i < header.size(); i++) {
            columns.add(header.get(i).isEmpty() ? "Spalte " + (i + 1) : header.get(i));
        }
        columns.add(DESCRIPTION_COLUMN);
        return columns;
    }

    private static List<String> withDescription(List<String> row, int width, String description) {
        List<String> result = new ArrayList<>(row);
        while (result.size() < width) {
            result.add("");
        }
        while (result.size() > width) {
            result.remove(result.size() - 1);
        }
        result.add(shorten(description));
        return result;
    }

    /** Collapses the spaces banks use as padding and cuts the text to 160 characters. */
    static String shorten(String text) {
        String clean = text.replaceAll("\\s+", " ").trim();
        return clean.length() <= MAX_DESCRIPTION ? clean : clean.substring(0, MAX_DESCRIPTION).trim();
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (!value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private static String cell(List<String> row, int index) {
        return index >= 0 && index < row.size() && row.get(index) != null ? row.get(index) : "";
    }
}
