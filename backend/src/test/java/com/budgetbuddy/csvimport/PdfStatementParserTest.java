package com.budgetbuddy.csvimport;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Recognising transaction lines in statement text (#15). */
class PdfStatementParserTest {

    @Test
    void readsTransactionLinesAndSkipsEverythingElse() {
        String text = """
                Kontoauszug Nr. 12/2026          Seite 1
                IBAN AT12 3456 7890 1234 5678
                Alter Kontostand                 1.000,00
                03.12.2026  BILLA DANKT 1234          -23,40
                03.12.2026 04.12.2026 Gehalt Dezember   1.250,00 +
                05.12.26    Miete   Wohnung            450,00-
                06.12.2026  Rückzahlung Anna             15,00 H
                07.12.2026  Strom Wien Energie           60,00 S
                08.12.2026  Kino                         12,50 EUR
                Neuer Kontostand                 1.719,70
                """;

        assertEquals(List.of(
                List.of("03.12.2026", "BILLA DANKT 1234", "-23,40"),
                List.of("03.12.2026", "Gehalt Dezember", "1.250,00"),
                List.of("05.12.26", "Miete Wohnung", "-450,00"),
                List.of("06.12.2026", "Rückzahlung Anna", "15,00"),
                List.of("07.12.2026", "Strom Wien Energie", "-60,00"),
                List.of("08.12.2026", "Kino", "12,50")
        ), PdfStatementParser.parse(text));
    }

    @Test
    void ignoresTheRunningBalanceAfterTheAmount() {
        String text = """
                03.12.2026  BILLA DANKT 1234     -23,40     976,60
                04.12.2026  Gehalt             1.250,00   2.226,60
                """;

        assertEquals(List.of(
                List.of("03.12.2026", "BILLA DANKT 1234", "-23,40"),
                List.of("04.12.2026", "Gehalt", "1.250,00")
        ), PdfStatementParser.parse(text));
    }

    @Test
    void addsTheStatementYearToDatesWithoutYear() {
        String text = """
                Kontoauszug 01.12.2026 - 31.12.2026
                07.12.  Spar Filiale 1234         12,90 S
                """;

        assertEquals(List.of(List.of("07.12.2026", "Spar Filiale 1234", "-12,90")),
                PdfStatementParser.parse(text));
    }

    @Test
    void addsFollowingTextLinesToTheDescription() {
        String text = """
                10.12.2026  Überweisung                -35,00
                Max Muster
                Geschenk Weihnachten
                Referenz 123 456
                11.12.2026  HOFER DANKT                -8,15
                Neuer Kontostand           1.000,00
                Seite 2 von 2
                """;

        assertEquals(List.of(
                List.of("10.12.2026", "Überweisung Max Muster Geschenk Weihnachten", "-35,00"),
                List.of("11.12.2026", "HOFER DANKT", "-8,15")
        ), PdfStatementParser.parse(text));
    }

    @Test
    void returnsNothingWhenNoLineLooksLikeATransaction() {
        assertEquals(List.of(), PdfStatementParser.parse("Sehr geehrte Kundin,\nvielen Dank.\n"));
    }
}
