package com.budgetbuddy.savingsgoal;

import com.budgetbuddy.common.MoneyRules;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A savings goal. The target date must lie in the future. savedAmount is optional: on create it is the amount
 * already saved (default 0), on update it corrects the saved amount (null keeps it).
 */
public record SavingsGoalRequest(
        @NotBlank(message = "Bitte gib dem Sparziel einen Namen.")
        @Size(max = 80, message = "Der Name darf höchstens 80 Zeichen lang sein.")
        String name,
        @NotNull(message = MoneyRules.REQUIRED)
        @DecimalMin(value = "0.0", inclusive = false, message = MoneyRules.POSITIVE)
        @Digits(integer = MoneyRules.INTEGER_DIGITS, fraction = MoneyRules.FRACTION_DIGITS, message = MoneyRules.DIGITS)
        BigDecimal targetAmount,
        @NotNull(message = "Bitte gib ein Zieldatum ein.")
        @Future(message = "Das Zieldatum muss in der Zukunft liegen.")
        LocalDate targetDate,
        @DecimalMin(value = "0.0", message = "Der gesparte Betrag darf nicht negativ sein.")
        @Digits(integer = MoneyRules.INTEGER_DIGITS, fraction = MoneyRules.FRACTION_DIGITS, message = MoneyRules.DIGITS)
        BigDecimal savedAmount
) {
}
