package com.budgetbuddy.category;

import com.budgetbuddy.common.DescriptionRules;
import com.budgetbuddy.recurring.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** A category the user chose for a description; it is suggested again for the same description. */
@Entity
@Table(
        name = "category_rule",
        uniqueConstraints = @UniqueConstraint(name = "uk_category_rule_key", columnNames = {"description_key", "type"})
)
public class CategoryRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "description_key", nullable = false, length = DescriptionRules.MAX_LENGTH)
    private String descriptionKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, length = 80)
    private String category;

    protected CategoryRule() {
    }

    public CategoryRule(String descriptionKey, TransactionType type, String category) {
        this.descriptionKey = descriptionKey;
        this.type = type;
        this.category = category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCategory() {
        return category;
    }
}
