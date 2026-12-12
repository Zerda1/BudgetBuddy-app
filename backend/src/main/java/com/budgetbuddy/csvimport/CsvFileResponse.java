package com.budgetbuddy.csvimport;

import java.util.List;

/**
 * The columns (from the header line) and data rows of an uploaded CSV file.
 * Nothing is saved at this step.
 */
public record CsvFileResponse(String fileName, List<String> columns, List<List<String>> rows) {
}
