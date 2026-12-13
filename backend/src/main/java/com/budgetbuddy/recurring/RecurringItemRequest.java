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

public record RecurringItemRequest(
        @NotBlank @Size(max = DescriptionRules.MAX_LENGTH, message = DescriptionRules.TOO_LONG) String description,
        @NotNull(message = MoneyRules.REQUIRED)
        @DecimalMin(value = "0.0", inclusive = false, message = MoneyRules.POSITIVE)
        @Digits(integer = MoneyRules.INTEGER_DIGITS, fraction = MoneyRules.FRACTION_DIGITS, message = MoneyRules.DIGITS)
        BigDecimal amount,
        @NotBlank @Size(max = 80) String category,
        @NotNull TransactionType type,
        @NotNull LocalDate nextOccurrenceDate
) {
}
