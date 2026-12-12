package com.budgetbuddy.csvimport;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CsvConfirmRequest(
        @NotNull @Size(max = CsvImportService.MAX_ROWS, message = "Höchstens 1000 Zeilen auf einmal.")
        List<ImportRowRequest> rows
) {
}
