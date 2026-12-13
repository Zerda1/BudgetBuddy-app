package com.budgetbuddy.overview;

import com.budgetbuddy.common.Period;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Overview for one month ({@code ?month=2026-12}) or any period
 * ({@code ?from=2026-01-01&to=2026-12-31}).
 */
@RestController
@RequestMapping("/api/overview")
public class MonthlyOverviewController {

    private final MonthlyOverviewService service;

    public MonthlyOverviewController(MonthlyOverviewService service) {
        this.service = service;
    }

    @GetMapping
    public MonthlyOverviewResponse getOverview(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return service.getOverview(Period.fromRequest(month, from, to));
    }
}
