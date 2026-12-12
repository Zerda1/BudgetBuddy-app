package com.budgetbuddy.recurring;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecurringItemRequest(
        @NotBlank @Size(max = 160) String description,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal amount,
        @NotBlank @Size(max = 80) String category,
        @NotNull TransactionType type,
        @NotNull LocalDate nextOccurrenceDate
) {
}
