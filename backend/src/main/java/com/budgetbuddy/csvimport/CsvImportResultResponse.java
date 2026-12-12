package com.budgetbuddy.csvimport;

import java.util.List;

/**
 * Result of saving the confirmed rows.
 *
 * @param imported number of saved transactions
 * @param skipped  confirmed rows that were not saved, with the reason
 */
public record CsvImportResultResponse(int imported, List<SkippedRow> skipped) {

    public record SkippedRow(int rowNumber, String reason) {
    }
}
