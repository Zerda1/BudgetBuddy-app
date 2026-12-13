package com.budgetbuddy.category;

import com.budgetbuddy.recurring.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRuleRepository extends JpaRepository<CategoryRule, Long> {

    Optional<CategoryRule> findByDescriptionKeyAndType(String descriptionKey, TransactionType type);
}
