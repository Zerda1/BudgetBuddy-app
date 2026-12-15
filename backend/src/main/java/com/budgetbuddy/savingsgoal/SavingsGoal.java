package com.budgetbuddy.savingsgoal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "savings_goal")
public class SavingsGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "target_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal targetAmount;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Column(name = "saved_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal savedAmount;

    @OneToMany(mappedBy = "goal", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    private List<SavingsContribution> contributions = new ArrayList<>();

    protected SavingsGoal() {
    }

    public SavingsGoal(String name, BigDecimal targetAmount, LocalDate targetDate) {
        update(name, targetAmount, targetDate);
        this.savedAmount = BigDecimal.ZERO;
    }

    public void update(String name, BigDecimal targetAmount, LocalDate targetDate) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.targetDate = targetDate;
    }

    /** Puts money aside for this goal; it leaves the account balance on {@code date}. */
    public void addContribution(BigDecimal amount, LocalDate date) {
        this.savedAmount = savedAmount.add(amount);
        contributions.add(new SavingsContribution(this, amount, date));
    }

    /**
     * Older versions only kept the total. Money saved without a dated
     * contribution is recorded once on {@code date}, so it leaves the balance too.
     *
     * @return true if a contribution was added
     */
    boolean recordUndatedSavings(LocalDate date) {
        BigDecimal dated = contributions.stream()
                .map(SavingsContribution::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal undated = savedAmount.subtract(dated);
        if (undated.signum() <= 0) {
            return false;
        }
        contributions.add(new SavingsContribution(this, undated, date));
        return true;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public BigDecimal getSavedAmount() {
        return savedAmount;
    }
}
