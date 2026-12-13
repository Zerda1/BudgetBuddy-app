package com.budgetbuddy.insights;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A hint the user dismissed; it is not shown again. */
@Entity
@Table(name = "insight_dismissal")
public class InsightDismissal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "insight_key", nullable = false, unique = true, length = 200)
    private String insightKey;

    protected InsightDismissal() {
    }

    public InsightDismissal(String insightKey) {
        this.insightKey = insightKey;
    }

    public String getInsightKey() {
        return insightKey;
    }
}
