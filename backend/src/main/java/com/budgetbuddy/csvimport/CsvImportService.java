package com.budgetbuddy.csvimport;

import com.budgetbuddy.common.DescriptionRules;
import com.budgetbuddy.common.FieldValidationException;
import com.budgetbuddy.common.MoneyRules;
import com.budgetbuddy.recurring.TransactionCategories;
import com.budgetbuddy.recurring.TransactionRequest;
import com.budgetbuddy.recurring.TransactionService;
import com.budgetbuddy.recurring.TransactionType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class CsvImportService {

    static final int MAX_ROWS = 1000;
    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");

    private final TransactionService transactions;
    private final Validator validator;

    public CsvImportService(TransactionService transactions, Validator validator) {
        this.transactions = transactions;
        this.validator = validator;
    }

    /** Reads the file into columns and rows. Nothing is saved. */
    public CsvFileResponse read(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw badRequest("Die Datei ist leer.");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String lowerName = name.toLowerCase(Locale.ROOT);
        if (!lowerName.endsWith(".csv") && !lowerName.endsWith(".txt")) {
            throw badRequest("Dieses Dateiformat wird nicht unterstützt. Bitte wähle eine CSV-Datei.");
        }

        String text = decode(readBytes(file));
        if (text.chars().anyMatch(c -> Character.isISOControl(c) && c != '\n' && c != '\r' && c != '\t')) {
            throw badRequest("Die Datei ist nicht lesbar. Bitte wähle eine CSV-Datei mit Text.");
        }

        List<List<String>> lines = CsvParser.parse(text, CsvParser.detectDelimiter(text));
        Optional<BankPresets.Preset> preset = BankPresets.detect(lines);
        if (preset.isPresent()) {
            BankPresets.Preset bank = preset.get();
            if (bank.rows().isEmpty()) {
                throw badRequest("Die Datei enthält keine Buchungen, nur eine Kopfzeile.");
            }
            if (bank.rows().size() > MAX_ROWS) {
                throw badRequest("Die Datei hat mehr als " + MAX_ROWS + " Zeilen. Bitte teile sie auf.");
            }
            return new CsvFileResponse(name, bank.columns(), bank.rows(), bank.bank(), bank.mapping(),
                    bank.firstLine());
        }
        if (lines.isEmpty() || lines.get(0).size() < 2) {
            throw badRequest("In der Datei wurden keine Spalten erkannt. Trenne die Spalten mit ; , oder Tab.");
        }
        if (lines.size() < 2) {
            throw badRequest("Die Datei enthält keine Buchungen, nur eine Kopfzeile.");
        }
        if (lines.size() - 1 > MAX_ROWS) {
            throw badRequest("Die Datei hat mehr als " + MAX_ROWS + " Zeilen. Bitte teile sie auf.");
        }

        List<String> columns = new ArrayList<>();
        List<String> header = lines.get(0);
        for (int i = 0; i < header.size(); i++) {
            columns.add(header.get(i).isEmpty() ? "Spalte " + (i + 1) : header.get(i));
        }
        return new CsvFileResponse(name, columns, lines.subList(1, lines.size()), null, null, 2);
    }

    /** Converts each raw row into a preview row and explains what is wrong with it. */
    public List<ImportRowResponse> check(CsvCheckRequest request) {
        List<ImportRowResponse> result = new ArrayList<>();
        int firstLine = request.firstLine() == null ? 2 : request.firstLine();
        for (int i = 0; i < request.rows().size(); i++) {
            result.add(checkRow(i + firstLine, request.rows().get(i), request.mapping()));
        }
        return result;
    }

    /**
     * Saves the confirmed rows one by one with the same rules as a manual
     * entry. Rows that break a rule are skipped and reported, the rest are saved.
     */
    public CsvImportResultResponse confirm(CsvConfirmRequest request) {
        int imported = 0;
        List<CsvImportResultResponse.SkippedRow> skipped = new ArrayList<>();
        for (ImportRowRequest row : request.rows()) {
            TransactionRequest transaction = new TransactionRequest(
                    row.description(), row.amount(), row.category(), row.type(), row.transactionDate()
            );
            Set<ConstraintViolation<TransactionRequest>> violations = validator.validate(transaction);
            if (!violations.isEmpty()) {
                skipped.add(new CsvImportResultResponse.SkippedRow(
                        row.rowNumber(), violations.iterator().next().getMessage()));
                continue;
            }
            try {
                transactions.create(transaction);
                imported++;
            } catch (FieldValidationException exception) {
                skipped.add(new CsvImportResultResponse.SkippedRow(row.rowNumber(), exception.getMessage()));
            }
        }
        return new CsvImportResultResponse(imported, skipped);
    }

    private ImportRowResponse checkRow(int rowNumber, List<String> row, ColumnMapping mapping) {
        List<String> hardProblems = new ArrayList<>();
        List<String> fixableProblems = new ArrayList<>();

        String dateText = cell(row, mapping.date());
        LocalDate date = CsvValueParser.parseDate(dateText).orElse(null);
        if (date == null) {
            hardProblems.add(dateText.isEmpty() ? "Datum fehlt" : "Datum „" + dateText + "“ nicht erkannt");
        }

        String amountText = cell(row, mapping.amount());
        BigDecimal signedAmount = CsvValueParser.parseAmount(amountText).orElse(null);
        BigDecimal amount = signedAmount == null ? null : signedAmount.abs();
        if (signedAmount == null) {
            hardProblems.add(amountText.isEmpty() ? "Betrag fehlt" : "Betrag „" + amountText + "“ nicht erkannt");
        } else if (amount.signum() == 0) {
            hardProblems.add("Betrag ist 0");
        } else if (!fitsMoneyRules(amount)) {
            hardProblems.add(MoneyRules.DIGITS);
        }

        // Long bank texts are shortened instead of rejected.
        String description = DescriptionRules.shorten(cell(row, mapping.description()));

        TransactionType type = signedAmount != null && signedAmount.signum() > 0
                ? TransactionType.INCOME
                : TransactionType.EXPENSE;
        if (mapping.type() != null) {
            String typeText = cell(row, mapping.type());
            Optional<Boolean> income = CsvValueParser.parseIncome(typeText);
            if (income.isPresent()) {
                type = income.get() ? TransactionType.INCOME : TransactionType.EXPENSE;
            } else {
                fixableProblems.add("Art „" + typeText + "“ nicht erkannt, bitte wählen");
            }
        }

        String categoryText = mapping.category() == null ? "" : cell(row, mapping.category());
        String category = matchCategory(type, categoryText);
        if (type == TransactionType.EXPENSE && category.isEmpty()) {
            fixableProblems.add(categoryText.isEmpty()
                    ? "Bitte Kategorie wählen"
                    : "Kategorie „" + categoryText + "“ nicht in der Liste, bitte wählen");
        }

        List<String> problems = new ArrayList<>(hardProblems);
        problems.addAll(fixableProblems);
        return new ImportRowResponse(
                rowNumber,
                date,
                description,
                amount,
                type,
                category,
                problems.isEmpty() ? null : String.join("; ", problems),
                hardProblems.isEmpty() && !fixableProblems.isEmpty()
        );
    }

    /** Finds the category in the list for the type, ignoring case; empty if not found. */
    private String matchCategory(TransactionType type, String value) {
        List<String> allowed = type == TransactionType.EXPENSE
                ? TransactionCategories.EXPENSE
                : TransactionCategories.INCOME;
        return allowed.stream().filter(name -> name.equalsIgnoreCase(value.trim())).findFirst().orElse("");
    }

    private boolean fitsMoneyRules(BigDecimal amount) {
        BigDecimal normalized = amount.stripTrailingZeros();
        int fractionDigits = Math.max(normalized.scale(), 0);
        int integerDigits = normalized.precision() - normalized.scale();
        return fractionDigits <= MoneyRules.FRACTION_DIGITS && integerDigits <= MoneyRules.INTEGER_DIGITS;
    }

    private String cell(List<String> row, Integer index) {
        if (index == null || index >= row.size() || row.get(index) == null) {
            return "";
        }
        return row.get(index).trim();
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw badRequest("Die Datei konnte nicht gelesen werden.");
        }
    }

    /** Reads UTF-8 (with or without BOM); falls back to Windows-1252, which many banks use. */
    private String decode(byte[] bytes) {
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException exception) {
            text = new String(bytes, WINDOWS_1252);
        }
        return text.startsWith("﻿") ? text.substring(1) : text;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
