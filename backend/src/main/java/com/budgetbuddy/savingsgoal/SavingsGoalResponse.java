package com.budgetbuddy.savingsgoal;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A savings goal with its progress.
 *
 * @param progressPercent saved amount as a percentage of the target, at most 100
 * @param monthlyAmountNeeded amount to save per month to reach the goal on time
 */
public record SavingsGoalResponse(
        Long id,
        String name,
        BigDecimal targetAmount,
        LocalDate targetDate,
        BigDecimal savedAmount,
        BigDecimal remainingAmount,
        int progressPercent,
        BigDecimal monthlyAmountNeeded,
        boolean reached
) {
}
