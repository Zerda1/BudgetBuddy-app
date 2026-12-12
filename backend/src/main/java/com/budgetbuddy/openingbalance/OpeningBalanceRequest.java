package com.budgetbuddy.openingbalance;

import com.budgetbuddy.common.MoneyRules;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Opening balance. Zero and negative amounts are allowed.
 */
public record OpeningBalanceRequest(
        @NotNull(message = MoneyRules.REQUIRED)
        @Digits(integer = MoneyRules.INTEGER_DIGITS, fraction = MoneyRules.FRACTION_DIGITS, message = MoneyRules.DIGITS)
        BigDecimal amount,
        @NotNull(message = "Bitte gib ein Datum ein.") LocalDate effectiveDate
) {
}
