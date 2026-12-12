package com.budgetbuddy.csvimport;

import com.budgetbuddy.recurring.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A preview row the user confirmed, possibly with a corrected category or type. */
public record ImportRowRequest(
        int rowNumber,
        LocalDate transactionDate,
        String description,
        BigDecimal amount,
        TransactionType type,
        String category
) {
}
