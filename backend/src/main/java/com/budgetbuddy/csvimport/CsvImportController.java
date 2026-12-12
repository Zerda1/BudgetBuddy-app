package com.budgetbuddy.csvimport;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * CSV import in three steps: read the file, check the rows with a column
 * mapping (preview), then save only the confirmed rows.
 */
@RestController
@RequestMapping("/api/imports/csv")
public class CsvImportController {

    private final CsvImportService service;

    public CsvImportController(CsvImportService service) {
        this.service = service;
    }

    @PostMapping
    public CsvFileResponse read(@RequestParam("file") MultipartFile file) {
        return service.read(file);
    }

    @PostMapping("/check")
    public List<ImportRowResponse> check(@Valid @RequestBody CsvCheckRequest request) {
        return service.check(request);
    }

    @PostMapping("/confirm")
    public CsvImportResultResponse confirm(@Valid @RequestBody CsvConfirmRequest request) {
        return service.confirm(request);
    }
}
