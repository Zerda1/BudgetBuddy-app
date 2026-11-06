package com.budgetbuddy.overview;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record MonthlyOverviewResponse(
        YearMonth month,
        BigDecimal completedIncome,
        BigDecimal completedExpenses,
        BigDecimal completedNet,
        BigDecimal estimatedBalance,
        BigDecimal plannedIncome,
        BigDecimal plannedExpenses,
        BigDecimal plannedRemaining,
        boolean hasOpeningBalance,
        boolean hasMonthlyData,
        List<PlannedOccurrenceResponse> plannedOccurrences
) {
}
