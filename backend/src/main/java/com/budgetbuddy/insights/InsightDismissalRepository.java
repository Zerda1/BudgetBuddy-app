package com.budgetbuddy.insights;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InsightDismissalRepository extends JpaRepository<InsightDismissal, Long> {

    boolean existsByInsightKey(String insightKey);
}
