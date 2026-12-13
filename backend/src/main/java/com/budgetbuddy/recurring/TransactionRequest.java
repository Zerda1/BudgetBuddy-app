package com.budgetbuddy.recurring;

import com.budgetbuddy.common.DescriptionRules;
import com.budgetbuddy.common.MoneyRules;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A one-time income or expense. Description is optional; the category is
 * required for expenses and optional for income (see {@link TransactionCategories}).
 */
public record TransactionRequest(
        @Size(max = DescriptionRules.MAX_LENGTH, message = DescriptionRules.TOO_LONG) String description,
        @NotNull(message = MoneyRules.REQUIRED)
        @DecimalMin(value = "0.0", inclusive = false, message = MoneyRules.POSITIVE)
        @Digits(integer = MoneyRules.INTEGER_DIGITS, fraction = MoneyRules.FRACTION_DIGITS, message = MoneyRules.DIGITS)
        BigDecimal amount,
        @Size(max = 80) String category,
        @NotNull(message = "Bitte wähle Einnahme oder Ausgabe.") TransactionType type,
        @NotNull(message = "Bitte gib ein Datum ein.") LocalDate transactionDate
) {
}
