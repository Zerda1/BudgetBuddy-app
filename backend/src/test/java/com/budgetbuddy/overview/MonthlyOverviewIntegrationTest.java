package com.budgetbuddy.overview;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemRepository;
import com.budgetbuddy.savingsgoal.SavingsGoalRepository;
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
}
