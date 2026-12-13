package com.budgetbuddy.category;

import com.budgetbuddy.recurring.TransactionType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Keyword rules for category suggestions (#7). */
class CategoryRulesTest {

    @ParameterizedTest(name = "{0} \"{1}\" -> {2}")
    @CsvSource(delimiter = '|', nullValues = "NONE", value = {
            "EXPENSE | Spotify Premium        | Abos",
            "EXPENSE | BILLA DANKT 1234       | Lebensmittel",
            "EXPENSE | Miete Dezember         | Wohnen",
            "EXPENSE | ÖBB Ticket Wien-Graz   | Mobilität",
            "EXPENSE | Kino Cineplexx         | Freizeit",
            "EXPENSE | Sparziel Urlaub        | NONE",
            "EXPENSE | Überweisung an Max     | NONE",
            "INCOME  | Gehalt November        | Gehalt",
            "INCOME  | Studienbeihilfe        | Stipendium",
            "INCOME  | Spotify                | NONE"
    })
    void matchesKeywordsAsWholeWords(TransactionType type, String description, String expected) {
        assertEquals(expected, CategoryRules.match(type, description).orElse(null));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Miete März 2026   | miete märz",
            "  BILLA   DANKT 1 | billa dankt",
            "123               | ''"
    })
    void keyIgnoresCaseDigitsAndSpaces(String description, String expected) {
        assertEquals(expected, CategoryRules.key(description));
    }
}
