package com.budgetbuddy.openingbalance;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:budgetbuddy;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class OpeningBalanceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OpeningBalanceRepository repository;

    @Autowired
    private RecurringItemRepository recurringItems;

    @Autowired
    private CompletedTransactionRepository transactions;

    @BeforeEach
    void clearOpeningBalance() {
        transactions.deleteAll();
        recurringItems.deleteAll();
        repository.deleteAll();
    }

    @Test
    void savesAndReturnsNegativeOpeningBalanceAndDate() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":-125.50,"effectiveDate":"2026-11-01"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount", is(-125.50)))
                .andExpect(jsonPath("$.effectiveDate", is("2026-11-01")));

        mockMvc.perform(get("/api/opening-balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount", is(-125.50)))
                .andExpect(jsonPath("$.effectiveDate", is("2026-11-01")));
    }

    @Test
    void rejectsMissingAmountWithoutSaving() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"effectiveDate":"2026-11-01"}
                                """))
                .andExpect(status().isBadRequest());

        org.junit.jupiter.api.Assertions.assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void completesRecurringOccurrenceOnceAndKeepsIntendedDayAfterShortMonth() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100.00,"effectiveDate":"2026-01-01"}
                                """))
                .andExpect(status().isOk());

        String itemId = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                                "/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Miete","amount":30.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-01-31"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();

        mockMvc.perform(get("/api/overview").param("month", "2026-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedExpenses", is(0)))
                .andExpect(jsonPath("$.plannedExpenses", is(30.00)));

        String completionPath = "/api/recurring-items/" + itemId + "/occurrences/2026-01-31/complete";
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(completionPath))
                .andExpect(status().isOk());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(completionPath))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2026-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedExpenses", is(30.00)))
                .andExpect(jsonPath("$.plannedExpenses", is(0)))
                .andExpect(jsonPath("$.estimatedBalance", is(70.00)));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                        "/api/recurring-items/" + itemId + "/occurrences/2026-02-28/complete"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/recurring-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nextOccurrenceDate", is("2026-03-31")));

        org.junit.jupiter.api.Assertions.assertEquals(2, transactions.count());
    }

    @Test
    void monthlyOverviewCombinesCompletedAndPlannedValuesForSelectedMonth() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":-50.00,"effectiveDate":"2026-04-01"}
                                """))
                .andExpect(status().isOk());

        String expenseId = com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                                "/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Strom","amount":20.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-04-15"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                                "/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Gehalt","amount":100.00,"category":"Einkommen","type":"INCOME","nextOccurrenceDate":"2026-04-20"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                        "/api/recurring-items/" + expenseId + "/occurrences/2026-04-15/complete"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2026-04"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedIncome", is(0)))
                .andExpect(jsonPath("$.completedExpenses", is(20.00)))
                .andExpect(jsonPath("$.completedNet", is(-20.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(-70.00)))
                .andExpect(jsonPath("$.plannedIncome", is(100.00)))
                .andExpect(jsonPath("$.plannedExpenses", is(0)))
                .andExpect(jsonPath("$.plannedRemaining", is(80.00)))
                .andExpect(jsonPath("$.hasOpeningBalance", is(true)))
                .andExpect(jsonPath("$.hasMonthlyData", is(true)));
    }

    @Test
    void rejectsNonPositiveRecurringAmount() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                                "/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Ungültig","amount":0,"category":"Sonstiges","type":"EXPENSE","nextOccurrenceDate":"2026-11-30"}
                                """))
                .andExpect(status().isBadRequest());

        org.junit.jupiter.api.Assertions.assertTrue(recurringItems.findAll().isEmpty());
    }

    @Test
    void acceptsZeroAndSeventeenIntegerDigitsExactly() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":0,"effectiveDate":"2026-01-01"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":"-12345678901234567.89","effectiveDate":"2026-01-01"}
                                """))
                .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertEquals(
                new java.math.BigDecimal("-12345678901234567.89"),
                repository.findById(1L).orElseThrow().getAmount()
        );
    }

    @Test
    void rejectsTooManyDigitsWithFieldErrorAndKeepsOldValue() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":250.00,"effectiveDate":"2026-01-01"}
                                """))
                .andExpect(status().isOk());

        for (String amount : new String[] {"\"123456789012345678\"", "\"10.123\""}) {
            mockMvc.perform(put("/api/opening-balance")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"amount":%s,"effectiveDate":"2026-02-01"}
                                    """.formatted(amount)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.amount", is("Höchstens 17 Stellen vor und 2 Stellen nach dem Komma.")));
        }

        mockMvc.perform(get("/api/opening-balance"))
                .andExpect(jsonPath("$.amount", is(250.00)))
                .andExpect(jsonPath("$.effectiveDate", is("2026-01-01")));
    }

    @Test
    void transactionsBeforeOpeningDateDoNotChangeEstimate() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100.00,"effectiveDate":"2026-05-10"}
                                """))
                .andExpect(status().isOk());
        for (String date : new String[] {"2026-05-09", "2026-05-10"}) {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                                    "/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"amount":30.00,"category":"Freizeit","type":"EXPENSE","transactionDate":"%s"}
                                    """.formatted(date)))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/api/overview").param("month", "2026-05"))
                .andExpect(jsonPath("$.completedExpenses", is(60.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(70.00)));
    }

    @Test
    void openingBalanceCanBeCorrected() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100.00,"effectiveDate":"2026-05-01"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":-20.50,"effectiveDate":"2026-06-01"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/opening-balance"))
                .andExpect(jsonPath("$.amount", is(-20.50)))
                .andExpect(jsonPath("$.effectiveDate", is("2026-06-01")));
        org.junit.jupiter.api.Assertions.assertEquals(1, repository.count());
    }
}
