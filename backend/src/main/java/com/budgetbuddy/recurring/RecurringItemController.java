package com.budgetbuddy.recurring;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/recurring-items")
public class RecurringItemController {

    private final RecurringItemService service;

    public RecurringItemController(RecurringItemService service) {
        this.service = service;
    }

    @GetMapping
    public List<RecurringItemResponse> list() {
        return service.list();
    }

    @PostMapping
    public RecurringItemResponse create(@Valid @RequestBody RecurringItemRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public RecurringItemResponse update(
            @PathVariable Long id,
            @Valid @RequestBody RecurringItemRequest request
    ) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/active")
    public RecurringItemResponse setActive(@PathVariable Long id, @RequestParam boolean value) {
        return service.setActive(id, value);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/occurrences/{date}/complete")
    public CompletedTransactionResponse completeOccurrence(
            @PathVariable Long id,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return service.completeOccurrence(id, date);
    }

    /** Undoes "received" or "paid" for the latest completed occurrence. */
    @DeleteMapping("/{id}/occurrences/{date}/complete")
    public ResponseEntity<Void> undoOccurrence(
            @PathVariable Long id,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        service.undoOccurrence(id, date);
        return ResponseEntity.noContent().build();
    }
}
