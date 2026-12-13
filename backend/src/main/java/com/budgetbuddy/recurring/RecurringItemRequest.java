package com.budgetbuddy.recurring;

import com.budgetbuddy.common.DescriptionRules;
import com.budgetbuddy.common.MoneyRules;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A monthly income or fixed expense. The category is required and must be
 * part of the fixed list for the type (see {@link TransactionCategories}).
 */
public record RecurringItemRequest(
        @NotBlank(message = "Bitte gib eine Beschreibung ein.")
        @Size(max = DescriptionRules.MAX_LENGTH, message = DescriptionRules.TOO_LONG) String description,
        @NotNull(message = MoneyRules.REQUIRED)
        @DecimalMin(value = "0.0", inclusive = false, message = MoneyRules.POSITIVE)
        @Digits(integer = MoneyRules.INTEGER_DIGITS, fraction = MoneyRules.FRACTION_DIGITS, message = MoneyRules.DIGITS)
        BigDecimal amount,
        @Size(max = 80) String category,
        @NotNull(message = "Bitte wähle Einnahme oder Ausgabe.") TransactionType type,
        @NotNull(message = "Bitte gib ein Datum ein.") LocalDate nextOccurrenceDate
) {
}
