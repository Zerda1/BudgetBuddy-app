package com.budgetbuddy.csvimport;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Column index for each transaction field. Date, description and amount are
 * required; category and type are optional (null when the file has no such column).
 * Without a type column, negative amounts are expenses and positive amounts income.
 */
public record ColumnMapping(
        @NotNull(message = "Bitte wähle die Spalte für das Datum.") @PositiveOrZero Integer date,
        @NotNull(message = "Bitte wähle die Spalte für die Beschreibung.") @PositiveOrZero Integer description,
        @NotNull(message = "Bitte wähle die Spalte für den Betrag.") @PositiveOrZero Integer amount,
        @PositiveOrZero Integer category,
        @PositiveOrZero Integer type
) {
}
