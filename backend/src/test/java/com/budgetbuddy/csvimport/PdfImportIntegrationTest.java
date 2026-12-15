package com.budgetbuddy.csvimport;

import com.budgetbuddy.BudgetBuddyApplication;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** PDF statement import (#15): read rows, explain unsupported files. */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:pdfimport;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class PdfImportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void readsTransactionsFromTextPdf() throws Exception {
        byte[] pdf = pdf(List.of(
                "Kontoauszug Dezember 2026",
                "03.12.2026  BILLA DANKT 1234   -23,40",
                "05.12.2026  Gehalt Dezember   1.250,00"
        ));

        mockMvc.perform(multipart("/api/imports/pdf").file(file("auszug.pdf", pdf)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName", is("auszug.pdf")))
                .andExpect(jsonPath("$.columns[0]", is("Datum")))
                .andExpect(jsonPath("$.bank", is("PDF-Kontoauszug")))
                .andExpect(jsonPath("$.mapping.amount", is(2)))
                .andExpect(jsonPath("$.firstLine", is(1)))
                .andExpect(jsonPath("$.rows", hasSize(2)))
                .andExpect(jsonPath("$.rows[0][1]", is("BILLA DANKT 1234")))
                .andExpect(jsonPath("$.rows[0][2]", is("-23,40")))
                .andExpect(jsonPath("$.rows[1][2]", is("1.250,00")));
    }

    @Test
    void explainsThatScannedPdfsWithoutTextAreNotSupported() throws Exception {
        mockMvc.perform(multipart("/api/imports/pdf").file(file("scan.pdf", pdf(List.of()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("gescannt")));
    }

    @Test
    void explainsWhenNoTransactionsAreFound() throws Exception {
        mockMvc.perform(multipart("/api/imports/pdf").file(file("brief.pdf", pdf(List.of("Sehr geehrte Kundin")))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("keine Buchungen")));
    }

    @Test
    void rejectsFilesThatAreNotPdfs() throws Exception {
        mockMvc.perform(multipart("/api/imports/pdf")
                        .file(file("kaputt.pdf", "kein pdf".getBytes(StandardCharsets.UTF_8))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("keine lesbare PDF")));
        mockMvc.perform(multipart("/api/imports/pdf")
                        .file(file("auszug.csv", "a;b".getBytes(StandardCharsets.UTF_8))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("PDF-Datei")));
    }

    private static MockMultipartFile file(String name, byte[] content) {
        return new MockMultipartFile("file", name, "application/pdf", content);
    }

    /** A one-page PDF with one text line per entry; no lines gives a page without text, like a scan. */
    private static byte[] pdf(List<String> lines) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            if (!lines.isEmpty()) {
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    content.beginText();
                    content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                    content.newLineAtOffset(50, 700);
                    for (String line : lines) {
                        content.showText(line);
                        content.newLineAtOffset(0, -16);
                    }
                    content.endText();
                }
            }
            document.save(out);
            return out.toByteArray();
        }
    }
}
