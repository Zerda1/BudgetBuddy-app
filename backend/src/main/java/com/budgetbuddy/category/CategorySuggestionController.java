package com.budgetbuddy.category;

import com.budgetbuddy.recurring.TransactionType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories/suggestion")
public class CategorySuggestionController {

    private final CategorySuggestionService service;

    public CategorySuggestionController(CategorySuggestionService service) {
        this.service = service;
    }

    @GetMapping
    public CategorySuggestion suggest(
            @RequestParam TransactionType type,
            @RequestParam(defaultValue = "") String description
    ) {
        return service.suggest(type, description);
    }
}
