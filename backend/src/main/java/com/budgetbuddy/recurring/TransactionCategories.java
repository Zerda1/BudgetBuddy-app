package com.budgetbuddy.recurring;

import com.budgetbuddy.common.FieldValidationException;

import java.util.List;

/**
 * Fixed category lists for one-time entries. Expenses need a category from
 * {@link #EXPENSE}. The income list follows with story #5.
 */
public final class TransactionCategories {

    public static final List<String> EXPENSE =
            List.of("Wohnen", "Lebensmittel", "Freizeit", "Mobilität", "Abos", "Sonstiges");
    public static final List<String> INCOME = List.of();

    private TransactionCategories() {
    }

    /**
     * Returns the trimmed category, or an empty string for income without a
     * category. Throws {@link FieldValidationException} when the category of
     * an expense is missing or not part of the list.
     */
    static String validate(TransactionType type, String category) {
        String value = category == null ? "" : category.trim();
        if (value.isEmpty()) {
            if (type == TransactionType.EXPENSE) {
                throw new FieldValidationException("category", "Bitte wähle eine Kategorie.");
            }
            return value;
        }
        if (type == TransactionType.EXPENSE && !EXPENSE.contains(value)) {
            throw new FieldValidationException("category", "Bitte wähle eine Kategorie aus der Liste.");
        }
        return value;
    }
}
