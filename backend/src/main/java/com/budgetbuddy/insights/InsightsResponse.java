package com.budgetbuddy.insights;

import com.budgetbuddy.recurring.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Hints for the selected month (#8).
 *
 * @param enoughData false when there are transactions in fewer than two months;
 *                   then no comparison is possible and both lists are empty
 */
public record InsightsResponse(
        boolean enoughData,
        List<RecurringPaymentHint> recurringPayments,
        List<SpendingHint> unusualSpending
) {

    /** At least three similar payments at roughly monthly intervals that are not set up as recurring items. */
    public record RecurringPaymentHint(
            String key,
            String description,
            TransactionType type,
            String category,
            BigDecimal typicalAmount,
            int occurrences,
            LocalDate firstDate,
            LocalDate lastDate
    ) {
    }

    /** Spending in a category that is more than 30 % and at least 20 € higher than in the previous month. */
    public record SpendingHint(
            String key,
            String category,
            BigDecimal currentMonth,
            BigDecimal previousMonth,
            int increasePercent
    ) {
    }
}
