package com.budgetbuddy.recurring;

import com.budgetbuddy.common.FieldValidationException;

import java.util.List;

/**
 * Fixed category lists for one-time entries. Expenses need a category from
 * {@link #EXPENSE}; income may have no category or one from {@link #INCOME}.
 */
public final class TransactionCategories {

    public static final List<String> EXPENSE =
            List.of("Wohnen", "Lebensmittel", "Freizeit", "Mobilität", "Abos", "Sonstiges");
    public static final List<String> INCOME =
            List.of("Gehalt", "Nebenjob", "Stipendium", "Geschenk", "Sonstiges");

    private TransactionCategories() {
    }

    /**
     * Returns the trimmed category, or an empty string for income without a
     * category. Throws {@link FieldValidationException} when the category is
     * missing for an expense or not part of the list for the type.
     */
    static String validate(TransactionType type, String category) {
        String value = category == null ? "" : category.trim();
        if (value.isEmpty()) {
            if (type == TransactionType.EXPENSE) {
                throw new FieldValidationException("category", "Bitte wähle eine Kategorie.");
            }
            return value;
        }
        return checkInList(type, value);
    }

    /** Like {@link #validate}, but the category is required for income too (recurring items). */
    static String validateRequired(TransactionType type, String category) {
        String value = category == null ? "" : category.trim();
        if (value.isEmpty()) {
            throw new FieldValidationException("category", "Bitte wähle eine Kategorie.");
        }
        return checkInList(type, value);
    }

    private static String checkInList(TransactionType type, String value) {
        List<String> allowed = type == TransactionType.INCOME ? INCOME : EXPENSE;
        if (!allowed.contains(value)) {
            throw new FieldValidationException("category", "Bitte wähle eine Kategorie aus der Liste.");
        }
        return value;
    }
}
