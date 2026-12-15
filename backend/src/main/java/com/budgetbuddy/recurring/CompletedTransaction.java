package com.budgetbuddy.recurring;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "completed_transaction",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_transaction_recurring_occurrence",
                columnNames = {"recurring_item_id", "occurrence_date"}
        )
)
public class CompletedTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "recurring_item_id")
    private Long recurringItemId;

    @Column(name = "occurrence_date")
    private LocalDate occurrenceDate;

    protected CompletedTransaction() {
    }

    public CompletedTransaction(RecurringItem item, LocalDate occurrenceDate) {
        this.description = item.getDescription();
        this.amount = item.getAmount();
        this.category = item.getCategory();
        this.type = item.getType();
        this.transactionDate = occurrenceDate;
        this.recurringItemId = item.getId();
        this.occurrenceDate = occurrenceDate;
    }

    public CompletedTransaction(
            String description,
            BigDecimal amount,
            String category,
            TransactionType type,
            LocalDate transactionDate
    ) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.transactionDate = transactionDate;
    }

    public void update(String description, BigDecimal amount, String category, TransactionType type, LocalDate date) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.transactionDate = date;
    }

    /**
     * Turns a paid occurrence into a normal booking, for example when its
     * recurring item is deleted. The amount stays in the balance.
     */
    public void detachFromRecurringItem() {
        this.recurringItemId = null;
        this.occurrenceDate = null;
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public TransactionType getType() {
        return type;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public Long getRecurringItemId() {
        return recurringItemId;
    }

    public LocalDate getOccurrenceDate() {
        return occurrenceDate;
    }
}
