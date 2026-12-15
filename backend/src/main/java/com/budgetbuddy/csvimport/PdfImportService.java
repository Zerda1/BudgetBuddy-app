package com.budgetbuddy.csvimport;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Reads a text-based PDF bank statement (#15) into the same columns and rows as
 * a CSV file, so the user maps, checks and confirms them in the same preview.
 * The columns are always date, description and amount, so the mapping step is
 * skipped; rows are numbered from 1 in the order they appear in the statement.
 * Nothing is saved here. Scanned PDFs (images without text) are not supported.
 */
@Service
public class PdfImportService {

    static final List<String> COLUMNS = List.of("Datum", "Beschreibung", "Betrag");
    static final String SOURCE = "PDF-Kontoauszug";
    private static final ColumnMapping MAPPING = new ColumnMapping(0, 1, 2);

    public CsvFileResponse read(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw badRequest("Die Datei ist leer.");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        if (!name.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw badRequest("Dieses Dateiformat wird nicht unterstützt. Bitte wähle eine PDF-Datei.");
        }

        String text = extractText(file);
        if (text.isBlank()) {
            throw badRequest("Diese PDF enthält keinen lesbaren Text, vermutlich ist sie gescannt. "
                    + "Gescannte Kontoauszüge werden nicht unterstützt.");
        }
        List<List<String>> rows = PdfStatementParser.parse(text);
        if (rows.isEmpty()) {
            throw badRequest("In der PDF wurden keine Buchungen erkannt. "
                    + "Erkannt werden Zeilen mit Datum am Anfang und Betrag am Ende.");
        }
        if (rows.size() > CsvImportService.MAX_ROWS) {
            throw badRequest("Die PDF enthält mehr als " + CsvImportService.MAX_ROWS + " Buchungen. Bitte teile sie auf.");
        }
        return new CsvFileResponse(name, COLUMNS, rows, SOURCE, MAPPING, 1);
    }

    private String extractText(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        } catch (InvalidPasswordException exception) {
            throw badRequest("Die PDF ist passwortgeschützt und kann nicht gelesen werden.");
        } catch (IOException exception) {
            throw badRequest("Die Datei ist keine lesbare PDF.");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
