package com.budgetbuddy.overview;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Values for one selected calendar month.
 *
 * @param estimatedBalance     opening balance plus completed transactions from the opening
 *                             date until the month's last day; null without opening balance
 *                             or when the month ends before the opening date
 * @param openingDate          date the opening balance applies from, or null
 * @param plannedOccurrences   open recurring occurrences dated in the selected month
 * @param overdueOccurrences   open recurring occurrences dated before the selected month and before today
 * @param savingsMonthlyNeeded monthly amount needed for open savings goals, or null without goals
 * @param savingsCovered       whether the planned remaining amount covers that amount, or null without goals
 */
public record MonthlyOverviewResponse(
        YearMonth month,
        BigDecimal completedIncome,
        BigDecimal completedExpenses,
        BigDecimal completedNet,
        BigDecimal estimatedBalance,
        LocalDate openingDate,
        BigDecimal plannedIncome,
        BigDecimal plannedExpenses,
        BigDecimal plannedRemaining,
        boolean hasOpeningBalance,
        boolean hasMonthlyData,
        List<PlannedOccurrenceResponse> plannedOccurrences,
        List<PlannedOccurrenceResponse> overdueOccurrences,
        BigDecimal savingsMonthlyNeeded,
        Boolean savingsCovered
) {
}
