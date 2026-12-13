package com.budgetbuddy.csvimport;

import java.util.List;

/**
 * The columns and data rows of an uploaded CSV file. For a recognised bank
 * export, bank and mapping are set; otherwise both are null and the columns
 * come from the header line. firstLine is the line number of the first row
 * in the file. Nothing is saved at this step.
 */
public record CsvFileResponse(
        String fileName,
        List<String> columns,
        List<List<String>> rows,
        String bank,
        ColumnMapping mapping,
        int firstLine
) {
}
