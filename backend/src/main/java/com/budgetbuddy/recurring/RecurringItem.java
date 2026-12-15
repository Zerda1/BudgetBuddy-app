package com.budgetbuddy.recurring;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recurring_item")
public class RecurringItem {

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

    @Column(name = "next_occurrence_date", nullable = false)
    private LocalDate nextOccurrenceDate;

    @Column(name = "intended_day", nullable = false)
    private int intendedDay;

    @Column(nullable = false)
    private boolean active;

    protected RecurringItem() {
    }

    public RecurringItem(
            String description,
            BigDecimal amount,
            String category,
            TransactionType type,
            LocalDate nextOccurrenceDate
    ) {
        update(description, amount, category, type, nextOccurrenceDate);
        this.active = true;
    }

    public void update(
            String description,
            BigDecimal amount,
            String category,
            TransactionType type,
            LocalDate nextOccurrenceDate
    ) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.nextOccurrenceDate = nextOccurrenceDate;
        this.intendedDay = nextOccurrenceDate.getDayOfMonth();
    }

    public void completeNextOccurrence() {
        YearMonth nextMonth = YearMonth.from(nextOccurrenceDate).plusMonths(1);
        this.nextOccurrenceDate = nextMonth.atDay(Math.min(intendedDay, nextMonth.lengthOfMonth()));
    }

    /**
     * Makes {@code occurrenceDate} open again after its payment was undone.
     * The intended day of the month is kept.
     */
    public void reopen(LocalDate occurrenceDate) {
        this.nextOccurrenceDate = occurrenceDate;
    }

    /**
     * Lists the monthly occurrences from the next occurrence date up to, but
     * excluding, {@code toExclusive}. Each occurrence keeps the intended day of
     * the month; in shorter months it falls on the last day instead.
     */
    public List<LocalDate> occurrencesBefore(LocalDate toExclusive) {
        List<LocalDate> dates = new ArrayList<>();
        YearMonth month = YearMonth.from(nextOccurrenceDate);
        LocalDate date = nextOccurrenceDate;
        while (date.isBefore(toExclusive)) {
            dates.add(date);
            month = month.plusMonths(1);
            date = month.atDay(Math.min(intendedDay, month.lengthOfMonth()));
        }
        return dates;
    }

    public void setActive(boolean active) {
        this.active = active;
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

    public LocalDate getNextOccurrenceDate() {
        return nextOccurrenceDate;
    }

    public boolean isActive() {
        return active;
    }
}
