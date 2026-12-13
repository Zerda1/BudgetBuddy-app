package com.budgetbuddy.csvimport;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * PDF import (#15): reads the statement into rows. Checking and saving use the
 * same endpoints as the CSV import ({@code /api/imports/csv/check} and {@code /confirm}).
 */
@RestController
@RequestMapping("/api/imports/pdf")
public class PdfImportController {

    private final PdfImportService service;

    public PdfImportController(PdfImportService service) {
        this.service = service;
    }

    @PostMapping
    public CsvFileResponse read(@RequestParam("file") MultipartFile file) {
        return service.read(file);
    }
}
