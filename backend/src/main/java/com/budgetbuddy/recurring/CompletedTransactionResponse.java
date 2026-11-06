package com.budgetbuddy.recurring;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompletedTransactionResponse(
        Long id,
        String description,
        BigDecimal amount,
        String category,
        TransactionType type,
        LocalDate transactionDate
) {
    static CompletedTransactionResponse from(CompletedTransaction transaction) {
        return new CompletedTransactionResponse(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getCategory(),
                transaction.getType(),
                transaction.getTransactionDate()
        );
    }
}
