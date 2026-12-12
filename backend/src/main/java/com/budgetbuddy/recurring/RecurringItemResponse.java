package com.budgetbuddy.recurring;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecurringItemResponse(
        Long id,
        String description,
        BigDecimal amount,
        String category,
        TransactionType type,
        LocalDate nextOccurrenceDate,
        boolean active
) {
    static RecurringItemResponse from(RecurringItem item) {
        return new RecurringItemResponse(
                item.getId(),
                item.getDescription(),
                item.getAmount(),
                item.getCategory(),
                item.getType(),
                item.getNextOccurrenceDate(),
                item.isActive()
        );
    }
}
