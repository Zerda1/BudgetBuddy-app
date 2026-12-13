package com.budgetbuddy.insights;

import java.math.BigDecimal;

/** Thresholds for the hints in #8, in one place so they are easy to find and change. */
final class InsightRules {

    /** Minimum number of similar payments before suggesting a recurring item. */
    static final int MIN_OCCURRENCES = 3;
    /** Allowed difference from the typical amount (±10 %). */
    static final BigDecimal AMOUNT_TOLERANCE = new BigDecimal("0.10");
    /** Days between two payments that still count as "roughly monthly". */
    static final int MIN_GAP_DAYS = 25;
    static final int MAX_GAP_DAYS = 35;
    /** How far back to look for recurring payments. */
    static final int LOOKBACK_MONTHS = 6;
    /** Spending increase that counts as unusual: more than 30 % and at least 20 €. */
    static final BigDecimal MIN_INCREASE_RATIO = new BigDecimal("1.30");
    static final BigDecimal MIN_INCREASE_AMOUNT = new BigDecimal("20.00");

    private InsightRules() {
    }
}
