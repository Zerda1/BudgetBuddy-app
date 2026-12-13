package com.budgetbuddy.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Days shown on a page, from {@code from} to {@code to}, both inclusive.
 * A period only filters what is shown; balances are always calculated
 * continuously from the opening balance.
 */
public record Period(LocalDate from, LocalDate to) {

    /** Longest period that can be shown at once. */
    public static final int MAX_YEARS = 10;

    public static Period ofMonth(YearMonth month) {
        return new Period(month.atDay(1), month.atEndOfMonth());
    }

    /**
     * Reads the request parameters: either {@code month} (yyyy-MM) or both
     * {@code from} and {@code to} (yyyy-MM-dd).
     */
    public static Period fromRequest(YearMonth month, LocalDate from, LocalDate to) {
        if (month != null) {
            return ofMonth(month);
        }
        if (from == null || to == null) {
            throw badRequest("Bitte wähle einen Monat oder einen Zeitraum mit Start- und Enddatum.");
        }
        if (to.isBefore(from)) {
            throw badRequest("Das Enddatum darf nicht vor dem Startdatum liegen.");
        }
        if (from.plusYears(MAX_YEARS).isBefore(to)) {
            throw badRequest("Der Zeitraum darf höchstens " + MAX_YEARS + " Jahre lang sein.");
        }
        return new Period(from, to);
    }

    /** First day after the period. */
    public LocalDate endExclusive() {
        return to.plusDays(1);
    }

    /** The calendar month if the period is exactly one whole month, otherwise null. */
    public YearMonth singleMonth() {
        YearMonth month = YearMonth.from(from);
        return from.equals(month.atDay(1)) && to.equals(month.atEndOfMonth()) ? month : null;
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
