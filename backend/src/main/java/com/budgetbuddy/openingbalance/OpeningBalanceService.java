package com.budgetbuddy.openingbalance;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpeningBalanceService {

    private static final long PERSONAL_BALANCE_ID = 1L;
    private final OpeningBalanceRepository repository;

    public OpeningBalanceService(OpeningBalanceRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public OpeningBalanceResponse getOpeningBalance() {
        return repository.findById(PERSONAL_BALANCE_ID)
                .map(this::toResponse)
                .orElseGet(() -> new OpeningBalanceResponse(null, null));
    }

    @Transactional
    public OpeningBalanceResponse saveOpeningBalance(OpeningBalanceRequest request) {
        OpeningBalance balance = new OpeningBalance(
                PERSONAL_BALANCE_ID,
                request.amount(),
                request.effectiveDate()
        );
        return toResponse(repository.save(balance));
    }

    private OpeningBalanceResponse toResponse(OpeningBalance balance) {
        return new OpeningBalanceResponse(balance.getAmount(), balance.getEffectiveDate());
    }
}
