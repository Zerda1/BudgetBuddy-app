package com.budgetbuddy.category;

/**
 * A suggested category.
 *
 * @param source LEARNED (the user chose it before for this description),
 *               RULE (keyword rule) or FALLBACK (no rule matched)
 */
public record CategorySuggestion(String category, String source) {
}
