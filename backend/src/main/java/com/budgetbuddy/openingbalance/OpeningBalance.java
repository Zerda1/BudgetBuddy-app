package com.budgetbuddy.openingbalance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "opening_balance")
public class OpeningBalance {

    @Id
    private Long id;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    protected OpeningBalance() {
    }

    public OpeningBalance(Long id, BigDecimal amount, LocalDate effectiveDate) {
        this.id = id;
        this.amount = amount;
        this.effectiveDate = effectiveDate;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }
}
