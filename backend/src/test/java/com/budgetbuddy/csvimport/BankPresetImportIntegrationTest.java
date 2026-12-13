package com.budgetbuddy.csvimport;

import com.budgetbuddy.common.DescriptionRules;

import com.budgetbuddy.BudgetBuddyApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Recognises Bank Austria and Raiffeisen exports (#48). The sample files are
 * anonymised: names, IBANs, BICs and references are made up.
 */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:bankpresets;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class BankPresetImportIntegrationTest {

    private static final String BANK_AUSTRIA_CSV = "﻿"
            + "EZ;Buchungsdatum;Valutadatum;Buchungstext;Interne Notiz;Währung;Betrag;Belegdaten;Belegnummer;"
            + "Auftraggebername;Auftraggeberkonto;Auftraggeber BIC;Empfängername;Empfängerkonto;Empfänger BIC;"
            + "Verwendungszweck;\n"
            + "1;02.03.2026;02.03.2026;POS 10,19 AT D20   BAECKEREI MUSTER        1010                    ;;EUR;"
            + "-10,19;;;;;;;;;;\n"
            + "2;03.03.2026;03.03.2026;SEPA Lastschrift Beispiel Versicherung AG;;EUR;-1.234,56;;;"
            + "Max Muster;AT000000000000000000;TESTATWWXXX;Beispiel Versicherung AG;AT000000000000000001;"
            + "TESTATWWXXX;Polizze 123;\n"
            + "3;05.03.2026;05.03.2026;Gutschrift Gehalt;;EUR;1.500,00;;;Firma Beispiel GmbH;"
            + "AT000000000000000002;TESTATWWXXX;;;;Lohn März;\n";

    private static final String LONG_TEXT = "Zahlungsempfänger: Beispiel Handels GmbH Verwendungszweck: "
            + "Bestellung 4711 IBAN Zahlungsempfänger: AT000000000000000003 BIC Zahlungsempfänger: TESTATWWXXX "
            + "Empfänger-Kennung: AT00ZZZ00000000000 Auftraggeberreferenz: 0000000000 Mandat: M-000000";

    private static final String RAIFFEISEN_CSV = ""
            + "04.03.2026;\"Verwendungszweck: Kartenzahlung Muster Café Zahlungsreferenz: 0000000001\";"
            + "04.03.2026;-9,60;EUR;04.03.2026 10:15:30:123\n"
            + "06.03.2026;\"" + LONG_TEXT + "\";06.03.2026;-1.234,56;EUR;06.03.2026 08:00:00:000\n"
            + "07.03.2026;\"Gutschrift Muster\";07.03.2026;25,00;EUR;07.03.2026 09:00:00:000\n";

    @Autowired
    private MockMvc mockMvc;

    private MockMultipartFile csv(String name, String content) {
        return new MockMultipartFile("file", name, "text/csv", content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void bankAustriaExportIsRecognisedAndMapped() throws Exception {
        mockMvc.perform(multipart("/api/imports/csv").file(csv("export.csv", BANK_AUSTRIA_CSV)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bank", is("Bank Austria")))
                .andExpect(jsonPath("$.firstLine", is(2)))
                .andExpect(jsonPath("$.rows", hasSize(3)))
                .andExpect(jsonPath("$.columns[1]", is("Buchungsdatum")))
                .andExpect(jsonPath("$.columns[17]", is("Beschreibung")))
                .andExpect(jsonPath("$.mapping.date", is(1)))
                .andExpect(jsonPath("$.mapping.amount", is(6)))
                .andExpect(jsonPath("$.mapping.description", is(17)))
                .andExpect(jsonPath("$.mapping.category", nullValue()))
                .andExpect(jsonPath("$.rows[0][17]", is("POS 10,19 AT D20 BAECKEREI MUSTER 1010")))
                .andExpect(jsonPath("$.rows[1][17]", is("Beispiel Versicherung AG")))
                .andExpect(jsonPath("$.rows[2][17]", is("Firma Beispiel GmbH")));
    }

    @Test
    void bankAustriaRowsAreCheckedWithSignedAmounts() throws Exception {
        String rows = """
                [["1","02.03.2026","02.03.2026","x","","EUR","-1.234,56","","","","","","","","","","","Versicherung"],
                 ["2","05.03.2026","05.03.2026","x","","EUR","1.500,00","","","","","","","","","","","Firma"]]
                """;
        mockMvc.perform(post("/api/imports/csv/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rows\":" + rows + ",\"mapping\":{\"date\":1,\"description\":17,\"amount\":6}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transactionDate", is("2026-03-02")))
                .andExpect(jsonPath("$[0].amount", is(1234.56)))
                .andExpect(jsonPath("$[0].type", is("EXPENSE")))
                .andExpect(jsonPath("$[1].amount", is(1500.0)))
                .andExpect(jsonPath("$[1].type", is("INCOME")));
    }

    @Test
    void raiffeisenExportWithoutHeaderIsRecognisedAndMapped() throws Exception {
        mockMvc.perform(multipart("/api/imports/csv").file(csv("Umsatzliste.csv", RAIFFEISEN_CSV)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bank", is("Raiffeisen")))
                .andExpect(jsonPath("$.firstLine", is(1)))
                .andExpect(jsonPath("$.rows", hasSize(3)))
                .andExpect(jsonPath("$.columns", hasSize(7)))
                .andExpect(jsonPath("$.mapping.date", is(0)))
                .andExpect(jsonPath("$.mapping.amount", is(3)))
                .andExpect(jsonPath("$.mapping.description", is(6)))
                .andExpect(jsonPath("$.rows[0][0]", is("04.03.2026")))
                .andExpect(jsonPath("$.rows[0][3]", is("-9,60")))
                .andExpect(jsonPath("$.rows[0][6]",
                        is("Verwendungszweck: Kartenzahlung Muster Café Zahlungsreferenz: 0000000001")))
                .andExpect(jsonPath("$.rows[1][6]", is(DescriptionRules.shorten(LONG_TEXT))));
    }

    @Test
    void raiffeisenRowsAreNumberedFromTheFirstLine() throws Exception {
        String rows = "[[\"04.03.2026\",\"x\",\"04.03.2026\",\"-9,60\",\"EUR\",\"t\",\"Muster Café\"]]";
        mockMvc.perform(post("/api/imports/csv/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rows\":" + rows
                                + ",\"mapping\":{\"date\":0,\"description\":6,\"amount\":3},\"firstLine\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rowNumber", is(1)))
                .andExpect(jsonPath("$[0].amount", is(9.6)))
                .andExpect(jsonPath("$[0].type", is("EXPENSE")))
                .andExpect(jsonPath("$[0].description", is("Muster Café")));
    }

    @Test
    void shortenCutsLongTextsTo255Characters() {
        String longer = LONG_TEXT + " " + LONG_TEXT;
        assertTrue(longer.length() > 255);
        assertEquals(255, DescriptionRules.shorten(longer).length());
        assertTrue(DescriptionRules.shorten(longer).endsWith("…"));
        assertEquals("a b", DescriptionRules.shorten("  a   b  "));
    }

    @Test
    void otherFilesFallBackToManualMapping() throws Exception {
        String other = """
                Buchungstag;Verwendungszweck;Betrag
                01.03.2026;Miete;-450,00
                """;
        mockMvc.perform(multipart("/api/imports/csv").file(csv("andere-bank.csv", other)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bank", nullValue()))
                .andExpect(jsonPath("$.mapping", nullValue()))
                .andExpect(jsonPath("$.columns", hasSize(3)))
                .andExpect(jsonPath("$.rows", hasSize(1)));
    }
}
