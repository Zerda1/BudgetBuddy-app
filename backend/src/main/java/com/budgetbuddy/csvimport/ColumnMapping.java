package com.budgetbuddy.csvimport;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Column index for each transaction field. Bank exports have no category or type
 * column: negative amounts are expenses, positive amounts income, and the category
 * is chosen in the preview.
 */
public record ColumnMapping(
        @NotNull(message = "Bitte wähle die Spalte für das Datum.") @PositiveOrZero Integer date,
        @NotNull(message = "Bitte wähle die Spalte für die Beschreibung.") @PositiveOrZero Integer description,
        @NotNull(message = "Bitte wähle die Spalte für den Betrag.") @PositiveOrZero Integer amount
) {
}
