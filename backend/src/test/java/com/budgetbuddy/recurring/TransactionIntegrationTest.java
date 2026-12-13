package com.budgetbuddy.recurring;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:transactions;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class TransactionIntegrationTest {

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

    @Test
    void oneTimeTransactionsCanBeCreatedListedUpdatedAndDeleted() throws Exception {
        String transactionId = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"description":"Supermarkt","amount":42.50,"category":"Lebensmittel","type":"EXPENSE","transactionDate":"2026-11-12"}
                                        """))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.description", is("Supermarkt")))
                        .andReturn()
                        .getResponse()
                        .getContentAsString(),
                "$.id"
        ).toString();

        mockMvc.perform(get("/api/transactions").param("month", "2026-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount", is(42.50)));
        mockMvc.perform(get("/api/transactions").param("month", "2026-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(put("/api/transactions/" + transactionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Einkauf","amount":45.00,"category":"Lebensmittel","type":"EXPENSE","transactionDate":"2026-11-13"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("Einkauf")))
                .andExpect(jsonPath("$.amount", is(45.00)));

        mockMvc.perform(delete("/api/transactions/" + transactionId))
                .andExpect(status().isNoContent());
        assertTrue(transactions.findAll().isEmpty());
    }

    @Test
    void oneTimeIncomeAndExpenseAreIncludedInMonthlyOverviewAndBalance() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100.00,"effectiveDate":"2026-11-01"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Gehalt","amount":500.00,"category":"Gehalt","type":"INCOME","transactionDate":"2026-11-05"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Einkauf","amount":75.00,"category":"Lebensmittel","type":"EXPENSE","transactionDate":"2026-11-10"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedIncome", is(500.00)))
                .andExpect(jsonPath("$.completedExpenses", is(75.00)))
                .andExpect(jsonPath("$.completedNet", is(425.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(525.00)));
    }

    @Test
    void acceptsDescriptionsUpTo255CharactersAndEditsThem() throws Exception {
        String longest = "a".repeat(255);
        String body = """
                {"description":"%s","amount":10.00,"category":"Sonstiges","type":"EXPENSE","transactionDate":"2026-11-10"}
                """;
        String id = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body.formatted(longest)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.description", is(longest)))
                        .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();

        mockMvc.perform(put("/api/transactions/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.formatted("b".repeat(255))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.formatted("a".repeat(256))))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("255 Zeichen")));
    }

    @Test
    void rejectsNonPositiveTransactionsWithoutSaving() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Ungültige Ausgabe","amount":0,"category":"Sonstiges","type":"EXPENSE","transactionDate":"2026-11-10"}
                                """))
                .andExpect(status().isBadRequest());

        assertTrue(transactions.findAll().isEmpty());
    }

    @Test
    void recurringOccurrencesCannotBeDeletedAsOneTimeTransactions() throws Exception {
        String recurringId = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/recurring-items")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"description":"Miete","amount":30.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-11-15"}
                                        """))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString(),
                "$.id"
        ).toString();
        String transactionId = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post(
                                "/api/recurring-items/" + recurringId + "/occurrences/2026-11-15/complete"))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString(),
                "$.id"
        ).toString();

        mockMvc.perform(delete("/api/transactions/" + transactionId))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedExpenses", is(30.00)));
    }

    @Test
    void acceptsSeventeenIntegerAndTwoFractionDigitsExactly() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":"12345678901234567.89","category":"Wohnen","type":"EXPENSE","transactionDate":"2026-11-10"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("12345678901234567.89")));

        assertEquals(new BigDecimal("12345678901234567.89"), transactions.findAll().get(0).getAmount());
    }

    @Test
    void rejectsInvalidAmountsWithFieldErrorAndSavesNothing() throws Exception {
        for (String amount : new String[] {"null", "-5", "\"123456789012345678\"", "\"1.999\""}) {
            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"amount":%s,"category":"Wohnen","type":"EXPENSE","transactionDate":"2026-11-10"}
                                    """.formatted(amount)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.amount").isString());
        }

        assertTrue(transactions.findAll().isEmpty());
    }

    @Test
    void expenseNeedsCategoryFromFixedList() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":10,"type":"EXPENSE","transactionDate":"2026-11-10"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category", is("Bitte wähle eine Kategorie.")));
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":10,"category":"Urlaub","type":"EXPENSE","transactionDate":"2026-11-10"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category").isString());
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":10,"category":"Gehalt","type":"EXPENSE","transactionDate":"2026-11-10"}
                                """))
                .andExpect(status().isBadRequest());

        assertTrue(transactions.findAll().isEmpty());
    }

    @Test
    void incomeCategoryAndDescriptionAreOptional() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":250,"type":"INCOME","transactionDate":"2026-11-03"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("")))
                .andExpect(jsonPath("$.description", is("")));
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":50,"category":"Geschenk","type":"INCOME","transactionDate":"2026-11-04"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("Geschenk")));
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":50,"category":"Wohnen","type":"INCOME","transactionDate":"2026-11-04"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category").isString());

        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(jsonPath("$.completedIncome", is(300.00)));
    }

    @Test
    void listsFixedCategories() throws Exception {
        mockMvc.perform(get("/api/transactions/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expense[0]", is("Wohnen")))
                .andExpect(jsonPath("$.income[0]", is("Gehalt")));
    }

    @Test
    void editingUsesSameValidationAndLeavesEntryUnchangedOnError() throws Exception {
        String id = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"description":"Kino","amount":12.00,"category":"Freizeit","type":"EXPENSE","transactionDate":"2026-11-08"}
                                        """))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();

        mockMvc.perform(put("/api/transactions/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Kino","amount":0,"category":"Freizeit","type":"EXPENSE","transactionDate":"2026-11-08"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").isString());
        mockMvc.perform(put("/api/transactions/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Kino","amount":15,"type":"EXPENSE","transactionDate":"2026-11-08"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category").isString());

        CompletedTransaction unchanged = transactions.findAll().get(0);
        assertEquals(0, new BigDecimal("12.00").compareTo(unchanged.getAmount()));
        assertEquals("Freizeit", unchanged.getCategory());
    }

    @Test
    void editingMovesEntryToNewMonthInOverview() throws Exception {
        String id = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"description":"Ticket","amount":40,"category":"Mobilität","type":"EXPENSE","transactionDate":"2026-10-30"}
                                        """))
                        .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();

        mockMvc.perform(put("/api/transactions/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Ticket","amount":45,"category":"Mobilität","type":"EXPENSE","transactionDate":"2026-11-02"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2026-10"))
                .andExpect(jsonPath("$.completedExpenses", is(0)));
        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(jsonPath("$.completedExpenses", is(45.00)));
    }

    @Test
    void editingMissingEntryReturnsNotFound() throws Exception {
        mockMvc.perform(put("/api/transactions/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":10,"category":"Wohnen","type":"EXPENSE","transactionDate":"2026-11-10"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", is("Buchung nicht gefunden.")));

        assertTrue(transactions.findAll().isEmpty());
    }

    @Test
    void deletingMissingEntryReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":10,"category":"Wohnen","type":"EXPENSE","transactionDate":"2026-11-10"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/transactions/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", is("Buchung nicht gefunden.")));

        assertEquals(1, transactions.count());
    }

    @Test
    void deletingEntryUpdatesOverviewAndBalance() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100.00,"effectiveDate":"2026-11-01"}
                                """))
                .andExpect(status().isOk());
        String id = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"amount":30,"category":"Abos","type":"EXPENSE","transactionDate":"2026-11-05"}
                                        """))
                        .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();
        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(jsonPath("$.estimatedBalance", is(70.00)));

        mockMvc.perform(delete("/api/transactions/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(jsonPath("$.completedExpenses", is(0)))
                .andExpect(jsonPath("$.estimatedBalance", is(100.00)));
    }
}
