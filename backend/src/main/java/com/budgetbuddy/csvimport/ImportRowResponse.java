package com.budgetbuddy.csvimport;

import com.budgetbuddy.recurring.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One row of the import preview.
 *
 * @param rowNumber line number in the file (the header is line 1)
 * @param problem   why the row cannot be imported as it is, or null when it is valid
 * @param fixable   true when the problem is only the category or type, which the
 *                  user can correct in the preview
 * @param suggested true when the file had no category and the category is a
 *                  suggestion from the description (#7), which the user can change
 */
public record ImportRowResponse(
        int rowNumber,
        LocalDate transactionDate,
        String description,
        BigDecimal amount,
        TransactionType type,
        String category,
        String problem,
        boolean fixable,
        boolean suggested
) {
}
