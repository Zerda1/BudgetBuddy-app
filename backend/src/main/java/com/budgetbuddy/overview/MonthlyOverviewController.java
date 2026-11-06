package com.budgetbuddy.overview;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/overview")
public class MonthlyOverviewController {

    private final MonthlyOverviewService service;

    public MonthlyOverviewController(MonthlyOverviewService service) {
        this.service = service;
    }

    @GetMapping
    public MonthlyOverviewResponse getOverview(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month
    ) {
        return service.getOverview(month);
    }
}
