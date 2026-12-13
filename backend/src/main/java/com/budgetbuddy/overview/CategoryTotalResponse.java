package com.budgetbuddy.overview;

import java.math.BigDecimal;

/**
 * Sum of the completed expenses of one category in the selected period,
 * one-time bookings and paid fixed costs together.
 */
public record CategoryTotalResponse(String category, BigDecimal amount) {
}
