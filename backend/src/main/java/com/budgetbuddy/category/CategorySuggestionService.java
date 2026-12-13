package com.budgetbuddy.category;

import com.budgetbuddy.recurring.TransactionCategories;
import com.budgetbuddy.recurring.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Suggests a category for a description (#7): first the category the user chose
 * before for the same description, then the keyword rules, otherwise "Sonstiges".
 */
@Service
public class CategorySuggestionService {

    private final CategoryRuleRepository rules;

    public CategorySuggestionService(CategoryRuleRepository rules) {
        this.rules = rules;
    }

    @Transactional(readOnly = true)
    public CategorySuggestion suggest(TransactionType type, String description) {
        String key = CategoryRules.key(description);
        if (!key.isEmpty()) {
            var learned = rules.findByDescriptionKeyAndType(key, type)
                    .map(CategoryRule::getCategory)
                    .filter(category -> allowed(type).contains(category));
            if (learned.isPresent()) {
                return new CategorySuggestion(learned.get(), "LEARNED");
            }
        }
        return CategoryRules.match(type, description)
                .map(category -> new CategorySuggestion(category, "RULE"))
                .orElse(new CategorySuggestion(CategoryRules.FALLBACK, "FALLBACK"));
    }

    /** Remembers the category of a saved entry, so the same description gets it as suggestion next time. */
    @Transactional
    public void remember(TransactionType type, String description, String category) {
        String key = CategoryRules.key(description);
        if (key.isEmpty() || category == null || !allowed(type).contains(category)) {
            return;
        }
        rules.findByDescriptionKeyAndType(key, type)
                .ifPresentOrElse(
                        rule -> rule.setCategory(category),
                        () -> rules.save(new CategoryRule(key, type, category))
                );
    }

    private List<String> allowed(TransactionType type) {
        return type == TransactionType.INCOME ? TransactionCategories.INCOME : TransactionCategories.EXPENSE;
    }
}
