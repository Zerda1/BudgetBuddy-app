package com.budgetbuddy.recurring;

import java.time.LocalDate;

/**
 * One not yet completed occurrence of a recurring item.
 *
 * @param item the recurring item
 * @param date the occurrence date
 */
public record RecurringOccurrence(RecurringItem item, LocalDate date) {

    /** Only the item's next occurrence can be marked as completed. */
    public boolean completable() {
        return date.equals(item.getNextOccurrenceDate());
    }
}
