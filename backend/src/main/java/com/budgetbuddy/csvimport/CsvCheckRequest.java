package com.budgetbuddy.csvimport;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Raw rows from {@link CsvFileResponse} plus the chosen column mapping.
 * firstLine is the line number of the first row in the file (default 2, after the header).
 */
public record CsvCheckRequest(
        @NotEmpty(message = "Die Datei enthält keine Buchungen.")
        @Size(max = CsvImportService.MAX_ROWS, message = "Höchstens 1000 Zeilen auf einmal.")
        List<List<String>> rows,
        @NotNull(message = "Bitte ordne die Spalten zu.") @Valid ColumnMapping mapping,
        @Positive Integer firstLine
) {
}
