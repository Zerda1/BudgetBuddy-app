package com.budgetbuddy.openingbalance;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/opening-balance")
public class OpeningBalanceController {

    private final OpeningBalanceService service;

    public OpeningBalanceController(OpeningBalanceService service) {
        this.service = service;
    }

    @GetMapping
    public OpeningBalanceResponse getOpeningBalance() {
        return service.getOpeningBalance();
    }

    @PutMapping
    public OpeningBalanceResponse saveOpeningBalance(@Valid @RequestBody OpeningBalanceRequest request) {
        return service.saveOpeningBalance(request);
    }
}
