package com.budgetbuddy.openingbalance;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OpeningBalanceRequest(
        @NotNull BigDecimal amount,
        @NotNull LocalDate effectiveDate
) {
}
