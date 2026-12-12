package com.budgetbuddy.recurring;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecurringItemRepository extends JpaRepository<RecurringItem, Long> {

    List<RecurringItem> findByActiveTrueAndNextOccurrenceDateGreaterThanEqualAndNextOccurrenceDateLessThan(
            LocalDate fromInclusive,
            LocalDate toExclusive
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select item from RecurringItem item where item.id = :id")
    Optional<RecurringItem> findByIdForUpdate(@Param("id") Long id);
}
