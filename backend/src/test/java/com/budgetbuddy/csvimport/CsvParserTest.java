package com.budgetbuddy.csvimport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvParserTest {

    @Test
    void detectsSemicolonCommaAndTab() {
        assertEquals(';', CsvParser.detectDelimiter("Datum;Betrag;Text\n1;2;3"));
        assertEquals(',', CsvParser.detectDelimiter("Date,Amount,Text\n1,2,3"));
        assertEquals('\t', CsvParser.detectDelimiter("Datum\tBetrag\n1\t2"));
    }

    @Test
    void readsQuotedCellsWithDelimitersQuotesAndLineBreaks() {
        String text = "Datum;Text;Betrag\r\n"
                + "01.03.2026;\"Miete; März\";-450,00\r\n"
                + "02.03.2026;\"Er sagte \"\"hallo\"\"\nzweite Zeile\";12\r\n"
                + "\r\n";

        List<List<String>> rows = CsvParser.parse(text, ';');

        assertEquals(3, rows.size());
        assertEquals(List.of("01.03.2026", "Miete; März", "-450,00"), rows.get(1));
        assertEquals("Er sagte \"hallo\"\nzweite Zeile", rows.get(2).get(1));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "-1.234,56|-1234.56",
            "1234.56|1234.56",
            "12,50 €|12.50",
            "EUR 12.50|12.50",
            "12,50-|-12.50",
            "+7|7",
            "-1,234.50|-1234.50"
    })
    void readsGermanAndEnglishAmounts(String text, String expected) {
        assertEquals(Optional.of(new BigDecimal(expected)), CsvValueParser.parseAmount(text));
    }

    @Test
    void rejectsTextAsAmount() {
        assertTrue(CsvValueParser.parseAmount("zwölf").isEmpty());
        assertTrue(CsvValueParser.parseAmount("").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"2026-03-01", "01.03.2026", "1.3.2026", "01.03.26", "01/03/2026"})
    void readsCommonDateFormats(String text) {
        assertEquals(Optional.of(LocalDate.of(2026, 3, 1)), CsvValueParser.parseDate(text));
    }
}
