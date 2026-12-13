package com.budgetbuddy.insights;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/insights")
public class InsightController {

    private final InsightService service;

    public InsightController(InsightService service) {
        this.service = service;
    }

    @GetMapping
    public InsightsResponse insights(@RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return service.insights(month);
    }

    @PostMapping("/dismissals")
    public ResponseEntity<Void> dismiss(@Valid @RequestBody DismissRequest request) {
        service.dismiss(request.key());
        return ResponseEntity.noContent().build();
    }

    public record DismissRequest(@NotBlank @Size(max = 200) String key) {
    }
}
