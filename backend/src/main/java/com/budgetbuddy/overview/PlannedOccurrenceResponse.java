package com.budgetbuddy.overview;

import com.budgetbuddy.recurring.RecurringItem;
import com.budgetbuddy.recurring.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PlannedOccurrenceResponse(
        Long recurringItemId,
        String description,
        BigDecimal amount,
        String category,
        TransactionType type,
        LocalDate date
) {
    static PlannedOccurrenceResponse from(RecurringItem item) {
        return new PlannedOccurrenceResponse(
                item.getId(),
                item.getDescription(),
                item.getAmount(),
                item.getCategory(),
                item.getType(),
                item.getNextOccurrenceDate()
        );
    }
}
