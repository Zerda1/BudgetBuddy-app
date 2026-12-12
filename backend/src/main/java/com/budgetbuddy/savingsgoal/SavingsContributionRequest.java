package com.budgetbuddy.savingsgoal;

import com.budgetbuddy.common.MoneyRules;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SavingsContributionRequest(
        @NotNull(message = MoneyRules.REQUIRED)
        @DecimalMin(value = "0.0", inclusive = false, message = MoneyRules.POSITIVE)
        @Digits(integer = MoneyRules.INTEGER_DIGITS, fraction = MoneyRules.FRACTION_DIGITS, message = MoneyRules.DIGITS)
        BigDecimal amount
) {
}
