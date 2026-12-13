package com.budgetbuddy.csvimport;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import com.budgetbuddy.recurring.CompletedTransaction;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CSV import (#14): read file, preview with mapping, confirm.
 */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:csvimport;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class CsvImportIntegrationTest {

    private static final String BANK_CSV = """
            Buchungstag;Verwendungszweck;Betrag;Kategorie
            01.03.2026;Miete März;-450,00;wohnen
            05.03.2026;Gehalt;1.200,00;
            07.03.2026;Kino;-12,50;Unterhaltung
            kein Datum;Fehler;-5,00;Freizeit
            09.03.2026;Ohne Betrag;abc;Freizeit
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CompletedTransactionRepository transactions;

    @Autowired
    private RecurringItemRepository recurringItems;

    @Autowired
    private OpeningBalanceRepository openingBalances;

    @BeforeEach
    void clearData() {
        transactions.deleteAll();
        recurringItems.deleteAll();
        openingBalances.deleteAll();
    }

    private MockMultipartFile csv(String name, String content, Charset charset) {
        return new MockMultipartFile("file", name, "text/csv", content.getBytes(charset));
    }

    @Test
    void readsColumnsAndRowsWithoutSaving() throws Exception {
        mockMvc.perform(multipart("/api/imports/csv").file(csv("umsaetze.csv", BANK_CSV, StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName", is("umsaetze.csv")))
                .andExpect(jsonPath("$.columns", hasSize(4)))
                .andExpect(jsonPath("$.columns[1]", is("Verwendungszweck")))
                .andExpect(jsonPath("$.rows", hasSize(5)))
                .andExpect(jsonPath("$.rows[0][1]", is("Miete März")));

        assertEquals(0, transactions.count());
    }

    @Test
    void readsWindows1252FilesWithUmlauts() throws Exception {
        mockMvc.perform(multipart("/api/imports/csv")
                        .file(csv("bank.csv", "Datum;Text;Betrag\n01.03.2026;Bäckerei;-3,20\n",
                                Charset.forName("windows-1252"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[0][1]", is("Bäckerei")));
    }

    @Test
    void rejectsUnsupportedUnreadableAndEmptyFiles() throws Exception {
        mockMvc.perform(multipart("/api/imports/csv").file(csv("auszug.pdf", BANK_CSV, StandardCharsets.UTF_8)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("Dateiformat wird nicht unterstützt")));
        mockMvc.perform(multipart("/api/imports/csv")
                        .file(new MockMultipartFile("file", "bild.csv", "text/csv", new byte[] {(byte) 0x89, 'P', 'N', 'G', 0, 1, 2})))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("nicht lesbar")));
        mockMvc.perform(multipart("/api/imports/csv").file(csv("leer.csv", "", StandardCharsets.UTF_8)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", is("Die Datei ist leer.")));
        mockMvc.perform(multipart("/api/imports/csv").file(csv("kopf.csv", "Datum;Betrag\n", StandardCharsets.UTF_8)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("keine Buchungen")));
        mockMvc.perform(multipart("/api/imports/csv").file(csv("eine.csv", "nur text\nnoch mehr\n", StandardCharsets.UTF_8)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("keine Spalten")));
    }

    @Test
    void previewMapsColumnsAndExplainsInvalidRows() throws Exception {
        mockMvc.perform(post("/api/imports/csv/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rows":[
                                  ["01.03.2026","Miete März","-450,00","wohnen"],
                                  ["05.03.2026","Gehalt","1.200,00",""],
                                  ["07.03.2026","Tierarzt","-12,50","Haustier"],
                                  ["kein Datum","Fehler","-5,00","Freizeit"],
                                  ["09.03.2026","Ohne Betrag","abc","Freizeit"],
                                  ["10.03.2026","Null","0,00","Freizeit"]
                                ],
                                "mapping":{"date":0,"description":1,"amount":2,"category":3}}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].rowNumber", is(2)))
                .andExpect(jsonPath("$[0].transactionDate", is("2026-03-01")))
                .andExpect(jsonPath("$[0].amount", is(450.00)))
                .andExpect(jsonPath("$[0].type", is("EXPENSE")))
                .andExpect(jsonPath("$[0].category", is("Wohnen")))
                .andExpect(jsonPath("$[0].problem", nullValue()))
                .andExpect(jsonPath("$[1].type", is("INCOME")))
                .andExpect(jsonPath("$[1].amount", is(1200.00)))
                .andExpect(jsonPath("$[1].problem", nullValue()))
                .andExpect(jsonPath("$[2].category", is("")))
                .andExpect(jsonPath("$[2].problem", containsString("Haustier")))
                .andExpect(jsonPath("$[2].fixable", is(true)))
                .andExpect(jsonPath("$[3].problem", containsString("Datum")))
                .andExpect(jsonPath("$[3].fixable", is(false)))
                .andExpect(jsonPath("$[4].problem", containsString("Betrag „abc“")))
                .andExpect(jsonPath("$[4].fixable", is(false)))
                .andExpect(jsonPath("$[5].problem", is("Betrag ist 0")));

        assertEquals(0, transactions.count());
    }

    @Test
    void fileCategoriesAreMappedToBudgetBuddyCategories() throws Exception {
        mockMvc.perform(post("/api/imports/csv/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rows":[
                                  ["02.03.2026","Billa","-23,40","Supermarkt"],
                                  ["03.03.2026","Kino","-12,50","Unterhaltung"],
                                  ["04.03.2026","Spotify","-10,99","Streaming"],
                                  ["05.03.2026","Firma","1.200,00","Lohn"]
                                ],
                                "mapping":{"date":0,"description":1,"amount":2,"category":3}}
                                """))
                .andExpect(jsonPath("$[0].category", is("Lebensmittel")))
                .andExpect(jsonPath("$[0].problem", nullValue()))
                .andExpect(jsonPath("$[1].category", is("Freizeit")))
                .andExpect(jsonPath("$[2].category", is("Abos")))
                .andExpect(jsonPath("$[3].category", is("Gehalt")));
    }

    @Test
    void typeColumnOverridesSignAndUnknownTypeCanBeFixed() throws Exception {
        mockMvc.perform(post("/api/imports/csv/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rows":[
                                  ["2026-03-01","Rückzahlung","20.00","Einnahme"],
                                  ["2026-03-02","Strom","60.00","Ausgabe"],
                                  ["2026-03-03","Rätsel","5.00","vielleicht"]
                                ],
                                "mapping":{"date":0,"description":1,"amount":2,"type":3}}
                                """))
                .andExpect(jsonPath("$[0].type", is("INCOME")))
                .andExpect(jsonPath("$[0].problem", nullValue()))
                .andExpect(jsonPath("$[1].type", is("EXPENSE")))
                .andExpect(jsonPath("$[1].problem", is("Bitte Kategorie wählen")))
                .andExpect(jsonPath("$[2].problem", containsString("Art „vielleicht“")))
                .andExpect(jsonPath("$[2].fixable", is(true)));
    }

    @Test
    void checkNeedsDateDescriptionAndAmountColumns() throws Exception {
        mockMvc.perform(post("/api/imports/csv/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rows":[["2026-03-01","x","1"]],"mapping":{"date":0,"amount":2}}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void confirmSavesOnlyConfirmedValidRowsAndReportsSkipped() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":1000.00,"effectiveDate":"2026-03-01"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/imports/csv/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rows":[
                                  {"rowNumber":2,"transactionDate":"2026-03-01","description":"Miete März","amount":450.00,"type":"EXPENSE","category":"Wohnen"},
                                  {"rowNumber":3,"transactionDate":"2026-03-05","description":"Gehalt","amount":1200.00,"type":"INCOME","category":""},
                                  {"rowNumber":4,"transactionDate":"2026-03-07","description":"Kino","amount":12.50,"type":"EXPENSE","category":"Freizeit"},
                                  {"rowNumber":5,"transactionDate":"2026-03-08","description":"Ohne Kategorie","amount":3.00,"type":"EXPENSE","category":""},
                                  {"rowNumber":6,"transactionDate":"2026-03-09","description":"Null","amount":0,"type":"EXPENSE","category":"Freizeit"}
                                ]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported", is(3)))
                .andExpect(jsonPath("$.skipped", hasSize(2)))
                .andExpect(jsonPath("$.skipped[0].rowNumber", is(5)))
                .andExpect(jsonPath("$.skipped[0].reason", is("Bitte wähle eine Kategorie.")))
                .andExpect(jsonPath("$.skipped[1].rowNumber", is(6)))
                .andExpect(jsonPath("$.skipped[1].reason", is("Der Betrag muss größer als 0 sein.")));

        List<CompletedTransaction> saved = transactions.findAll().stream()
                .sorted(Comparator.comparing(CompletedTransaction::getTransactionDate))
                .toList();
        assertEquals(3, saved.size());
        assertEquals("Miete März", saved.get(0).getDescription());

        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.completedIncome", is(1200.00)))
                .andExpect(jsonPath("$.completedExpenses", is(462.50)))
                .andExpect(jsonPath("$.estimatedBalance", is(1737.50)));
    }

    @Test
    void emptyConfirmationSavesNothing() throws Exception {
        mockMvc.perform(post("/api/imports/csv/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rows":[]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported", is(0)));

        assertTrue(transactions.findAll().isEmpty());
    }
}
