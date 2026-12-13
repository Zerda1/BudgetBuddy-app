package com.budgetbuddy.recurring;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompletedTransactionRepository extends JpaRepository<CompletedTransaction, Long> {

    Optional<CompletedTransaction> findByRecurringItemIdAndOccurrenceDate(Long recurringItemId, LocalDate occurrenceDate);

    List<CompletedTransaction> findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(
            LocalDate fromInclusive,
            LocalDate toExclusive
    );

    List<CompletedTransaction> findByTransactionDateGreaterThanEqualAndTransactionDateLessThanOrderByTransactionDateDescIdDesc(
            LocalDate fromInclusive,
            LocalDate toExclusive
    );

    List<CompletedTransaction> findByRecurringItemId(Long recurringItemId);

    boolean existsByRecurringItemIdAndOccurrenceDateAfter(Long recurringItemId, LocalDate occurrenceDate);
}
