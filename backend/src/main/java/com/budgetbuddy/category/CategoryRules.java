package com.budgetbuddy.category;

import com.budgetbuddy.recurring.TransactionType;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Keyword rules that map a transaction description to a category from
 * {@link com.budgetbuddy.recurring.TransactionCategories}. A keyword matches
 * as a whole word, ignoring case, so "Spar" does not match "Sparziel".
 */
public final class CategoryRules {

    /** Category for descriptions that match no rule. Exists for income and expenses. */
    public static final String FALLBACK = "Sonstiges";

    private record Rule(Pattern pattern, String category) {
    }

    private static final List<Rule> EXPENSE_RULES = List.of(
            rule("Abos", "spotify", "netflix", "disney", "amazon prime", "prime video", "youtube premium",
                    "apple music", "icloud", "dazn", "sky", "abo", "abonnement"),
            rule("Lebensmittel", "billa", "spar", "eurospar", "interspar", "hofer", "lidl", "penny", "merkur",
                    "rewe", "aldi", "edeka", "supermarkt", "bäckerei", "baeckerei"),
            rule("Wohnen", "miete", "strom", "gas", "wien energie", "betriebskosten", "internet", "magenta",
                    "a1", "drei", "versicherung", "haushaltsversicherung"),
            rule("Mobilität", "öbb", "oebb", "wiener linien", "tankstelle", "omv", "shell", "bp", "eni",
                    "uber", "bolt", "taxi", "parken", "klimaticket", "jahreskarte"),
            rule("Freizeit", "kino", "cineplexx", "restaurant", "café", "cafe", "bar", "mcdonald's", "mcdonalds",
                    "burger king", "pizza", "konzert", "theater", "steam", "fitness", "fitinn", "mrs sporty")
    );

    private static final List<Rule> INCOME_RULES = List.of(
            rule("Gehalt", "gehalt", "lohn", "salary"),
            rule("Stipendium", "stipendium", "studienbeihilfe", "beihilfe", "stipend"),
            rule("Nebenjob", "nebenjob", "minijob", "honorar", "werkvertrag"),
            rule("Geschenk", "geschenk", "geburtstag", "taschengeld")
    );

    private CategoryRules() {
    }

    /** Returns the category of the first matching rule, or empty when no keyword matches. */
    public static Optional<String> match(TransactionType type, String description) {
        if (description == null || description.isBlank()) {
            return Optional.empty();
        }
        List<Rule> rules = type == TransactionType.INCOME ? INCOME_RULES : EXPENSE_RULES;
        return rules.stream()
                .filter(rule -> rule.pattern().matcher(description).find())
                .map(Rule::category)
                .findFirst();
    }

    /**
     * Key under which a user's own choice is remembered: lower case, digits
     * removed, spaces collapsed. "Miete März 2026" and "Miete März 2027" share a key.
     */
    public static String key(String description) {
        if (description == null) {
            return "";
        }
        return description.toLowerCase(Locale.ROOT)
                .replaceAll("\\d", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static Rule rule(String category, String... keywords) {
        StringBuilder regex = new StringBuilder();
        for (String keyword : keywords) {
            if (!regex.isEmpty()) {
                regex.append('|');
            }
            regex.append(Pattern.quote(keyword));
        }
        // Word boundaries that also work for umlauts and apostrophes.
        Pattern pattern = Pattern.compile(
                "(?<![\\p{L}\\p{N}])(?:" + regex + ")(?![\\p{L}\\p{N}])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
        );
        return new Rule(pattern, category);
    }
}
