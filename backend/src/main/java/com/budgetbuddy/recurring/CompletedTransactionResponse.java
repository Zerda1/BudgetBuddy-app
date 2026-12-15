package com.budgetbuddy.recurring;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A completed booking.
 *
 * @param recurringItemId set when the booking is a paid or received occurrence of a
 *                        recurring item; it is then managed through that item
 * @param occurrenceDate  the occurrence it belongs to, or null for one-time bookings
 */
public record CompletedTransactionResponse(
        Long id,
        String description,
        BigDecimal amount,
        String category,
        TransactionType type,
        LocalDate transactionDate,
        Long recurringItemId,
        LocalDate occurrenceDate
) {
    static CompletedTransactionResponse from(CompletedTransaction transaction) {
        return new CompletedTransactionResponse(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getCategory(),
                transaction.getType(),
                transaction.getTransactionDate(),
                transaction.getRecurringItemId(),
                transaction.getOccurrenceDate()
        );
    }
}
