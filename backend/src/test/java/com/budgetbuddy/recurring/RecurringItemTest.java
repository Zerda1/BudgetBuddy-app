package com.budgetbuddy.recurring;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit test for scheduling the next monthly occurrence (#27).
 */
class RecurringItemTest {

    @ParameterizedTest(name = "{0} completed {1}x -> {2}")
    @CsvSource({
            // regular month
            "2026-03-15, 1, 2026-04-15",
            // year boundary
            "2026-12-15, 1, 2027-01-15",
            "2026-12-31, 1, 2027-01-31",
            // intended day 31 in shorter months
            "2026-01-31, 1, 2026-02-28",
            "2026-03-31, 1, 2026-04-30",
            // leap year
            "2028-01-31, 1, 2028-02-29",
            "2028-01-29, 1, 2028-02-29",
            // intended days 29 and 30 in a non-leap February
            "2027-01-29, 1, 2027-02-28",
            "2027-01-30, 1, 2027-02-28",
            // the intended day comes back after a short month
            "2026-01-31, 2, 2026-03-31",
            "2027-01-30, 2, 2027-03-30",
            "2027-01-29, 2, 2027-03-29"
    })
    void nextOccurrenceKeepsIntendedDayWherePossible(LocalDate start, int completions, LocalDate expected) {
        RecurringItem item = new RecurringItem(
                "Miete", new BigDecimal("450.00"), "Wohnen", TransactionType.EXPENSE, start
        );

        for (int i = 0; i < completions; i++) {
            item.completeNextOccurrence();
        }

        assertEquals(expected, item.getNextOccurrenceDate());
    }
}
