package com.budgetbuddy.recurring;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class RecurringItemService {

    private final RecurringItemRepository recurringItems;
    private final CompletedTransactionRepository transactions;

    public RecurringItemService(
            RecurringItemRepository recurringItems,
            CompletedTransactionRepository transactions
    ) {
        this.recurringItems = recurringItems;
        this.transactions = transactions;
    }

    @Transactional(readOnly = true)
    public List<RecurringItemResponse> list() {
        return recurringItems.findAll().stream().map(RecurringItemResponse::from).toList();
    }

    @Transactional
    public RecurringItemResponse create(RecurringItemRequest request) {
        RecurringItem item = new RecurringItem(
                request.description().trim(),
                request.amount(),
                request.category().trim(),
                request.type(),
                request.nextOccurrenceDate()
        );
        return RecurringItemResponse.from(recurringItems.save(item));
    }

    @Transactional
    public RecurringItemResponse update(Long id, RecurringItemRequest request) {
        RecurringItem item = getItem(id);
        if (transactions.findByRecurringItemIdAndOccurrenceDate(id, request.nextOccurrenceDate()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Diese Fälligkeit wurde für die Position bereits abgeschlossen."
            );
        }
        item.update(
                request.description().trim(),
                request.amount(),
                request.category().trim(),
                request.type(),
                request.nextOccurrenceDate()
        );
        return RecurringItemResponse.from(item);
    }

    @Transactional
    public RecurringItemResponse setActive(Long id, boolean active) {
        RecurringItem item = getItem(id);
        item.setActive(active);
        return RecurringItemResponse.from(item);
    }

    @Transactional
    public void delete(Long id) {
        recurringItems.delete(getItem(id));
    }

    @Transactional
    public CompletedTransactionResponse completeOccurrence(Long id, LocalDate occurrenceDate) {
        return transactions.findByRecurringItemIdAndOccurrenceDate(id, occurrenceDate)
                .map(CompletedTransactionResponse::from)
                .orElseGet(() -> completeNewOccurrence(id, occurrenceDate));
    }

    /**
     * Returns every open occurrence of every active item that falls before
     * {@code toExclusive}, starting at each item's next occurrence date.
     * Callers decide which of them are planned for a month and which are overdue.
     */
    @Transactional(readOnly = true)
    public List<RecurringOccurrence> findOpenOccurrencesBefore(LocalDate toExclusive) {
        return recurringItems.findByActiveTrueAndNextOccurrenceDateLessThan(toExclusive).stream()
                .flatMap(item -> item.occurrencesBefore(toExclusive).stream()
                        .map(date -> new RecurringOccurrence(item, date)))
                .sorted(Comparator.comparing(RecurringOccurrence::date))
                .toList();
    }

    private CompletedTransactionResponse completeNewOccurrence(Long id, LocalDate occurrenceDate) {
        RecurringItem item = recurringItems.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wiederkehrende Position nicht gefunden."));
        return transactions.findByRecurringItemIdAndOccurrenceDate(id, occurrenceDate)
                .map(CompletedTransactionResponse::from)
                .orElseGet(() -> {
                    if (!item.isActive() || !item.getNextOccurrenceDate().equals(occurrenceDate)) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Diese Fälligkeit ist gerade nicht offen.");
                    }

                    CompletedTransaction transaction = transactions.save(
                            new CompletedTransaction(item, occurrenceDate)
                    );
                    item.completeNextOccurrence();
                    return CompletedTransactionResponse.from(transaction);
                });
    }

    private RecurringItem getItem(Long id) {
        return recurringItems.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wiederkehrende Position nicht gefunden."));
    }
}
