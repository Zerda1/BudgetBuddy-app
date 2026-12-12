package com.budgetbuddy.common;

/**
 * Shared validation messages for money amounts. Amounts accept at most
 * 17 integer digits and 2 fractional digits.
 */
public final class MoneyRules {

    public static final int INTEGER_DIGITS = 17;
    public static final int FRACTION_DIGITS = 2;
    public static final String REQUIRED = "Bitte gib einen Betrag ein.";
    public static final String POSITIVE = "Der Betrag muss größer als 0 sein.";
    public static final String DIGITS = "Höchstens 17 Stellen vor und 2 Stellen nach dem Komma.";

    private MoneyRules() {
    }
}
