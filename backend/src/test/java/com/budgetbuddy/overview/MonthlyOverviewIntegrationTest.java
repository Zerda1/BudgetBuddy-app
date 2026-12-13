package com.budgetbuddy.overview;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemRepository;
import com.budgetbuddy.savingsgoal.SavingsGoalRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Monthly overview (#13): projected occurrences, overdue occurrences and the
 * estimated balance at the end of the selected month. All dates lie in the
 * past, so "today" does not change the results.
 */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:overview;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class MonthlyOverviewIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CompletedTransactionRepository transactions;

    @Autowired
    private RecurringItemRepository recurringItems;

    @Autowired
    private OpeningBalanceRepository openingBalances;

    @Autowired
    private SavingsGoalRepository savingsGoals;

    @BeforeEach
    void clearData() {
        transactions.deleteAll();
        recurringItems.deleteAll();
        openingBalances.deleteAll();
        savingsGoals.deleteAll();
    }

    private void createRecurring(String json) throws Exception {
        mockMvc.perform(post("/api/recurring-items").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }

    @Test
    void itemWithNextOccurrenceInAprilIsPlannedInMayAndJune() throws Exception {
        createRecurring("""
                {"description":"Handy","amount":20.00,"category":"Abos","type":"EXPENSE","nextOccurrenceDate":"2026-04-30"}
                """);

        mockMvc.perform(get("/api/overview").param("month", "2026-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plannedOccurrences", hasSize(1)))
                .andExpect(jsonPath("$.plannedOccurrences[0].date", is("2026-05-30")))
                .andExpect(jsonPath("$.plannedExpenses", is(20.00)))
                .andExpect(jsonPath("$.plannedRemaining", is(-20.00)));
        mockMvc.perform(get("/api/overview").param("month", "2026-06"))
                .andExpect(jsonPath("$.plannedOccurrences", hasSize(1)))
                .andExpect(jsonPath("$.plannedOccurrences[0].date", is("2026-06-30")))
                .andExpect(jsonPath("$.plannedOccurrences[0].completable", is(false)));
        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.plannedOccurrences", hasSize(0)))
                .andExpect(jsonPath("$.overdueOccurrences", hasSize(0)));
    }

    @Test
    void intendedDayIsKeptAfterShortMonths() throws Exception {
        createRecurring("""
                {"description":"Miete","amount":400.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-01-31"}
                """);

        mockMvc.perform(get("/api/overview").param("month", "2026-02"))
                .andExpect(jsonPath("$.plannedOccurrences[0].date", is("2026-02-28")));
        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.plannedOccurrences[0].date", is("2026-03-31")));
    }

    @Test
    void overdueOccurrencesAreListedSeparatelyAndNotPlannedForSelectedMonth() throws Exception {
        createRecurring("""
                {"description":"Gehalt","amount":1500.00,"category":"Gehalt","type":"INCOME","nextOccurrenceDate":"2026-03-25"}
                """);

        mockMvc.perform(get("/api/overview").param("month", "2026-05"))
                .andExpect(jsonPath("$.overdueOccurrences", hasSize(2)))
                .andExpect(jsonPath("$.overdueOccurrences[0].date", is("2026-03-25")))
                .andExpect(jsonPath("$.overdueOccurrences[0].completable", is(true)))
                .andExpect(jsonPath("$.overdueOccurrences[1].date", is("2026-04-25")))
                .andExpect(jsonPath("$.plannedOccurrences", hasSize(1)))
                .andExpect(jsonPath("$.plannedOccurrences[0].date", is("2026-05-25")))
                .andExpect(jsonPath("$.plannedIncome", is(1500.00)))
                .andExpect(jsonPath("$.plannedRemaining", is(1500.00)));
    }

    @Test
    void transactionsAfterSelectedMonthDoNotAffectItsEstimatedBalance() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100.00,"effectiveDate":"2026-03-01"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":50.00,"category":"Lebensmittel","type":"EXPENSE","transactionDate":"2026-03-31"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":500.00,"category":"Gehalt","type":"INCOME","transactionDate":"2026-04-01"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.estimatedBalance", is(50.00)));
        mockMvc.perform(get("/api/overview").param("month", "2026-04"))
                .andExpect(jsonPath("$.estimatedBalance", is(550.00)));
    }

    @Test
    void monthBeforeOpeningDateHasNoEstimatedBalance() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100.00,"effectiveDate":"2026-03-15"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2026-02"))
                .andExpect(jsonPath("$.hasOpeningBalance", is(true)))
                .andExpect(jsonPath("$.estimatedBalance", nullValue()))
                .andExpect(jsonPath("$.openingDate", is("2026-03-15")));
    }

    @Test
    void emptyMonthWithoutOpeningBalanceIsFlagged() throws Exception {
        mockMvc.perform(get("/api/overview").param("month", "2026-02"))
                .andExpect(jsonPath("$.hasOpeningBalance", is(false)))
                .andExpect(jsonPath("$.hasMonthlyData", is(false)))
                .andExpect(jsonPath("$.estimatedBalance", nullValue()))
                .andExpect(jsonPath("$.savingsMonthlyNeeded", nullValue()))
                .andExpect(jsonPath("$.savingsCovered", nullValue()));
    }

    private void saveOpeningBalance(String amount, String date) throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":%s,"effectiveDate":"%s"}
                                """.formatted(amount, date)))
                .andExpect(status().isOk());
    }

    private String createTransaction(String amount, String type, String date) throws Exception {
        String category = type.equals("INCOME") ? "Gehalt" : "Lebensmittel";
        String body = mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":%s,"category":"%s","type":"%s","transactionDate":"%s"}
                                """.formatted(amount, category, type, date)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id").toString();
    }

    @Test
    void endBalanceOfAMonthIsStartBalanceOfTheNextAcrossTheYearChange() throws Exception {
        saveOpeningBalance("1000.00", "2025-11-01");
        createTransaction("200.00", "EXPENSE", "2025-11-10");
        createTransaction("300.00", "EXPENSE", "2025-12-31");
        createTransaction("50.00", "INCOME", "2026-01-01");

        mockMvc.perform(get("/api/overview").param("month", "2025-12"))
                .andExpect(jsonPath("$.startBalance", is(800.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(500.00)));
        mockMvc.perform(get("/api/overview").param("month", "2026-01"))
                .andExpect(jsonPath("$.startBalance", is(500.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(550.00)))
                .andExpect(jsonPath("$.months", hasSize(1)));
        // A month without transactions keeps the balance.
        mockMvc.perform(get("/api/overview").param("month", "2026-02"))
                .andExpect(jsonPath("$.startBalance", is(550.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(550.00)));
    }

    @Test
    void changingAPastTransactionUpdatesAllLaterBalances() throws Exception {
        saveOpeningBalance("1000.00", "2026-01-01");
        String id = createTransaction("100.00", "EXPENSE", "2026-01-15");

        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.startBalance", is(900.00)));

        mockMvc.perform(put("/api/transactions/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":400.00,"category":"Lebensmittel","type":"EXPENSE","transactionDate":"2026-01-15"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.startBalance", is(600.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(600.00)));
    }

    @Test
    void periodFilterOnlyChangesWhatIsShownNotTheBalance() throws Exception {
        saveOpeningBalance("1000.00", "2025-06-01");
        createTransaction("100.00", "EXPENSE", "2025-07-05");
        createTransaction("2000.00", "INCOME", "2026-01-31");
        createTransaction("500.00", "EXPENSE", "2026-02-14");
        createTransaction("40.00", "EXPENSE", "2026-03-02");

        // Whole year 2026: starts with the end balance of 2025.
        mockMvc.perform(get("/api/overview").param("from", "2026-01-01").param("to", "2026-12-31"))
                .andExpect(jsonPath("$.month", nullValue()))
                .andExpect(jsonPath("$.startBalance", is(900.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(2360.00)))
                .andExpect(jsonPath("$.completedIncome", is(2000.00)))
                .andExpect(jsonPath("$.completedExpenses", is(540.00)))
                .andExpect(jsonPath("$.months", hasSize(12)))
                .andExpect(jsonPath("$.months[0].startBalance", is(900.00)))
                .andExpect(jsonPath("$.months[0].endBalance", is(2900.00)))
                .andExpect(jsonPath("$.months[1].startBalance", is(2900.00)))
                .andExpect(jsonPath("$.months[1].endBalance", is(2400.00)))
                .andExpect(jsonPath("$.months[11].endBalance", is(2360.00)));

        // Custom days: 14.02. to 02.03. counts both edge days.
        mockMvc.perform(get("/api/overview").param("from", "2026-02-14").param("to", "2026-03-02"))
                .andExpect(jsonPath("$.startBalance", is(2900.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(2360.00)))
                .andExpect(jsonPath("$.completedExpenses", is(540.00)))
                .andExpect(jsonPath("$.months", hasSize(2)))
                .andExpect(jsonPath("$.months[0].from", is("2026-02-14")))
                .andExpect(jsonPath("$.months[1].to", is("2026-03-02")));

        // The same month via "month" and via from/to gives the same result.
        mockMvc.perform(get("/api/overview").param("from", "2026-02-01").param("to", "2026-02-28"))
                .andExpect(jsonPath("$.month", is("2026-02")))
                .andExpect(jsonPath("$.estimatedBalance", is(2400.00)));
    }

    @Test
    void periodStartingBeforeOpeningDateHasNoStartBalance() throws Exception {
        saveOpeningBalance("100.00", "2026-03-15");

        mockMvc.perform(get("/api/overview").param("from", "2026-01-01").param("to", "2026-04-30"))
                .andExpect(jsonPath("$.startBalance", nullValue()))
                .andExpect(jsonPath("$.estimatedBalance", is(100.00)))
                .andExpect(jsonPath("$.months[1].endBalance", nullValue()))
                .andExpect(jsonPath("$.months[2].startBalance", nullValue()))
                .andExpect(jsonPath("$.months[2].endBalance", is(100.00)))
                .andExpect(jsonPath("$.months[3].startBalance", is(100.00)));
    }

    @Test
    void rejectsMissingOrReversedOrTooLongPeriods() throws Exception {
        mockMvc.perform(get("/api/overview").param("from", "2026-01-01"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/overview").param("from", "2026-03-01").param("to", "2026-02-01"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/overview").param("from", "2010-01-01").param("to", "2026-12-31"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/transactions").param("from", "2026-03-01").param("to", "2026-02-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void transactionListCanBeFilteredByPeriod() throws Exception {
        createTransaction("10.00", "EXPENSE", "2025-12-31");
        createTransaction("20.00", "EXPENSE", "2026-01-01");
        createTransaction("30.00", "EXPENSE", "2026-03-31");
        createTransaction("40.00", "EXPENSE", "2026-04-01");

        mockMvc.perform(get("/api/transactions").param("from", "2026-01-01").param("to", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void expensesByCategoryIncludePaidFixedCosts() throws Exception {
        saveOpeningBalance("1000.00", "2026-01-01");
        String rentId = JsonPath.read(mockMvc.perform(post("/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Miete","amount":500.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-01-01"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), "$.id").toString();
        mockMvc.perform(post("/api/recurring-items/" + rentId + "/occurrences/2026-01-01/complete"))
                .andExpect(status().isOk());
        createTransaction("30.00", "EXPENSE", "2026-01-10");
        createTransaction("20.00", "EXPENSE", "2026-01-20");
        createTransaction("99.00", "INCOME", "2026-01-21");

        mockMvc.perform(get("/api/overview").param("month", "2026-01"))
                .andExpect(jsonPath("$.completedExpenses", is(550.00)))
                .andExpect(jsonPath("$.expensesByCategory", hasSize(2)))
                .andExpect(jsonPath("$.expensesByCategory[0].category", is("Wohnen")))
                .andExpect(jsonPath("$.expensesByCategory[0].amount", is(500.00)))
                .andExpect(jsonPath("$.expensesByCategory[1].category", is("Lebensmittel")))
                .andExpect(jsonPath("$.expensesByCategory[1].amount", is(50.00)));
    }

    @Test
    void projectedBalanceAddsOpenOccurrencesOfThePeriod() throws Exception {
        saveOpeningBalance("1000.00", "2026-01-01");
        createTransaction("100.00", "EXPENSE", "2026-01-05");
        createRecurring("""
                {"description":"Gehalt","amount":1500.00,"category":"Gehalt","type":"INCOME","nextOccurrenceDate":"2026-01-28"}
                """);
        createRecurring("""
                {"description":"Miete","amount":600.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-01-30"}
                """);

        mockMvc.perform(get("/api/overview").param("month", "2026-01"))
                .andExpect(jsonPath("$.estimatedBalance", is(900.00)))
                .andExpect(jsonPath("$.projectedBalance", is(1800.00)));
        // Without an opening balance there is no projection either.
        openingBalances.deleteAll();
        mockMvc.perform(get("/api/overview").param("month", "2026-01"))
                .andExpect(jsonPath("$.projectedBalance", nullValue()));
    }
}
