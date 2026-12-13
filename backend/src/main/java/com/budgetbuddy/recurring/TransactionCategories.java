package com.budgetbuddy.recurring;

import com.budgetbuddy.common.FieldValidationException;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Fixed category lists for one-time entries. Expenses need a category from
 * {@link #EXPENSE}; income may have no category or one from {@link #INCOME}.
 */
public final class TransactionCategories {

    public static final List<String> EXPENSE =
            List.of("Wohnen", "Lebensmittel", "Freizeit", "Mobilität", "Abos", "Sonstiges");
    public static final List<String> INCOME =
            List.of("Gehalt", "Nebenjob", "Stipendium", "Geschenk", "Sonstiges");

    /**
     * Category names that banks and spreadsheets often use, mapped to the
     * BudgetBuddy category with the same meaning. Used by the import, so a file
     * category like "Supermarkt" becomes "Lebensmittel" instead of a new category.
     */
    private static final Map<String, String> EXPENSE_SYNONYMS = synonyms(
            "Wohnen", "miete", "wohnung", "haushalt", "strom", "energie", "gas", "heizung", "nebenkosten",
            "betriebskosten", "internet", "telefon", "handy", "versicherung", "versicherungen",
            "Lebensmittel", "supermarkt", "einkauf", "einkaufen", "lebensmittelhandel", "groceries", "drogerie",
            "Freizeit", "unterhaltung", "restaurant", "restaurants", "gastronomie", "ausgehen", "essen gehen",
            "kino", "sport", "hobby", "hobbys", "urlaub", "reisen", "kultur", "entertainment",
            "Mobilität", "mobilitaet", "verkehr", "transport", "auto", "tanken", "kraftstoff", "öffis",
            "öffentlicher verkehr", "fahrtkosten", "taxi",
            "Abos", "abo", "abonnement", "abonnements", "streaming", "mitgliedschaft", "mitgliedschaften",
            "subscriptions",
            "Sonstiges", "sonstige", "andere", "other", "diverses", "shopping"
    );
    private static final Map<String, String> INCOME_SYNONYMS = synonyms(
            "Gehalt", "lohn", "einkommen", "salary", "gehälter",
            "Nebenjob", "nebeneinkommen", "minijob", "honorar", "nebentätigkeit",
            "Stipendium", "beihilfe", "studienbeihilfe", "förderung", "stipendien",
            "Geschenk", "geschenke",
            "Sonstiges", "sonstige", "andere", "other", "rückerstattung", "erstattung", "gutschrift"
    );

    private TransactionCategories() {
    }

    /**
     * Finds the BudgetBuddy category for a name from an imported file: the
     * category itself (ignoring case) or a common synonym. Empty if none fits.
     */
    public static Optional<String> fromImport(TransactionType type, String name) {
        String key = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) {
            return Optional.empty();
        }
        List<String> allowed = type == TransactionType.EXPENSE ? EXPENSE : INCOME;
        Optional<String> exact = allowed.stream().filter(category -> category.equalsIgnoreCase(key)).findFirst();
        if (exact.isPresent()) {
            return exact;
        }
        Map<String, String> synonyms = type == TransactionType.EXPENSE ? EXPENSE_SYNONYMS : INCOME_SYNONYMS;
        return Optional.ofNullable(synonyms.get(key));
    }

    /** Builds a synonym map from "Category", synonym, synonym, "Category", synonym, ... */
    private static Map<String, String> synonyms(String... entries) {
        Map<String, String> map = new java.util.HashMap<>();
        String category = null;
        for (String entry : entries) {
            if (EXPENSE.contains(entry) || INCOME.contains(entry)) {
                category = entry;
            } else {
                map.put(entry, category);
            }
        }
        return Map.copyOf(map);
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
        List<String> allowed = type == TransactionType.EXPENSE ? EXPENSE : INCOME;
        if (!allowed.contains(value)) {
            throw new FieldValidationException("category", "Bitte wähle eine Kategorie aus der Liste.");
        }
        return value;
    }
}
