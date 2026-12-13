package com.budgetbuddy.overview;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Values for the selected period: one month, several months, a year or any
 * range of days. The period only filters what is shown; the balances come
 * from the continuous calculation in {@link RunningBalance}.
 *
 * @param month                the calendar month if the period is exactly one month, otherwise null
 * @param from                 first day of the period
 * @param to                   last day of the period
 * @param startBalance         estimated balance at the start of {@code from}; null without opening
 *                             balance or before the opening date
 * @param estimatedBalance     estimated balance at the end of {@code to}: opening balance plus completed
 *                             transactions from the opening date until that day; null without opening
 *                             balance or when the period ends before the opening date
 * @param openingDate          date the opening balance applies from, or null
 * @param plannedOccurrences   open recurring occurrences dated in the period
 * @param overdueOccurrences   open recurring occurrences dated before the period and before today
 * @param savingsMonthlyNeeded monthly amount needed for open savings goals, or null without goals
 *                             or when the period is not exactly one month
 * @param savingsCovered       whether the planned remaining amount covers that amount, or null
 * @param months               one row per calendar month in the period, oldest first
 * @param currentBalance       estimated balance today (opening balance plus completed transactions up to
 *                             today), independent of the period; null without opening balance or before
 *                             the opening date
 * @param openExpensesThisMonth open recurring expenses dated up to the end of the current month
 */
public record MonthlyOverviewResponse(
        YearMonth month,
        LocalDate from,
        LocalDate to,
        BigDecimal completedIncome,
        BigDecimal completedExpenses,
        BigDecimal completedNet,
        BigDecimal startBalance,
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
        Boolean savingsCovered,
        List<MonthBalanceResponse> months,
        BigDecimal currentBalance,
        BigDecimal openExpensesThisMonth
) {
}
