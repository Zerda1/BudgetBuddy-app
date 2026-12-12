package com.budgetbuddy.overview;

import com.budgetbuddy.recurring.RecurringItem;
import com.budgetbuddy.recurring.RecurringOccurrence;
import com.budgetbuddy.recurring.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * An open occurrence of a recurring item.
 *
 * @param completable true for the item's next occurrence, which is the only
 *                    one that can be marked as received or paid right now
 */
public record PlannedOccurrenceResponse(
        Long recurringItemId,
        String description,
        BigDecimal amount,
        String category,
        TransactionType type,
        LocalDate date,
        boolean completable
) {
    static PlannedOccurrenceResponse from(RecurringOccurrence occurrence) {
        RecurringItem item = occurrence.item();
        return new PlannedOccurrenceResponse(
                item.getId(),
                item.getDescription(),
                item.getAmount(),
                item.getCategory(),
                item.getType(),
                occurrence.date(),
                occurrence.completable()
        );
    }
}
