package com.budgetbuddy.savingsgoal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Money put aside for a savings goal on one day. Like a sub-account (N26
 * Spaces, Revolut Pockets): it leaves the account balance on that day but is
 * not an expense. Deleting the goal deletes its contributions, so the money
 * is back on the account.
 */
@Entity
@Table(name = "savings_contribution")
public class SavingsContribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goal_id", nullable = false)
    private SavingsGoal goal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "contribution_date", nullable = false)
    private LocalDate contributionDate;

    protected SavingsContribution() {
    }

    SavingsContribution(SavingsGoal goal, BigDecimal amount, LocalDate contributionDate) {
        this.goal = goal;
        this.amount = amount;
        this.contributionDate = contributionDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getContributionDate() {
        return contributionDate;
    }
}
