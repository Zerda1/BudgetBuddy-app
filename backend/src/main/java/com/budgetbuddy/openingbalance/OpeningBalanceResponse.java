package com.budgetbuddy.openingbalance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OpeningBalanceResponse(BigDecimal amount, LocalDate effectiveDate) {
}
