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

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Marking a recurring occurrence as received or paid (#27):
 * POST /api/recurring-items/{id}/occurrences/{date}/complete.
 */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:complete-occurrence;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class CompleteOccurrenceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CompletedTransactionRepository transactions;

    @Autowired
    private RecurringItemRepository recurringItems;

    @Autowired
    private OpeningBalanceRepository openingBalances;

    @BeforeEach
    void setUp() throws Exception {
        transactions.deleteAll();
        recurringItems.deleteAll();
        openingBalances.deleteAll();
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":1000.00,"effectiveDate":"2026-01-01"}
                                """))
                .andExpect(status().isOk());
    }

    private String createRent(String nextOccurrenceDate) throws Exception {
        return com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/recurring-items")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"description":"Miete","amount":450.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"%s"}
                                        """.formatted(nextOccurrenceDate)))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();
    }

    @Test
    void markingAsPaidCreatesOneTransactionAndChangesBalanceOnlyAfterwards() throws Exception {
        String id = createRent("2026-03-31");

        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.estimatedBalance", is(1000.00)))
                .andExpect(jsonPath("$.plannedExpenses", is(450.00)));

        mockMvc.perform(post("/api/recurring-items/" + id + "/occurrences/2026-03-31/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionDate", is("2026-03-31")))
                .andExpect(jsonPath("$.amount", is(450.00)));

        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.estimatedBalance", is(550.00)))
                .andExpect(jsonPath("$.completedExpenses", is(450.00)))
                .andExpect(jsonPath("$.plannedExpenses", is(0)));
        mockMvc.perform(get("/api/recurring-items"))
                .andExpect(jsonPath("$[0].nextOccurrenceDate", is("2026-04-30")));
        assertEquals(1, transactions.count());
    }

    @Test
    void repeatingTheCallDoesNotCreateDuplicate() throws Exception {
        String id = createRent("2026-03-31");
        String path = "/api/recurring-items/" + id + "/occurrences/2026-03-31/complete";
        String first = mockMvc.perform(post(path))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        mockMvc.perform(post(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(((Number) com.jayway.jsonpath.JsonPath.read(first, "$.id")).intValue())));

        assertEquals(1, transactions.count());
        mockMvc.perform(get("/api/overview").param("month", "2026-03"))
                .andExpect(jsonPath("$.estimatedBalance", is(550.00)));
        mockMvc.perform(get("/api/recurring-items"))
                .andExpect(jsonPath("$[0].nextOccurrenceDate", is("2026-04-30")));
    }

    @Test
    void unknownItemReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/recurring-items/999999/occurrences/2026-03-31/complete"))
                .andExpect(status().isNotFound());

        assertEquals(0, transactions.count());
    }

    @Test
    void occurrenceThatIsNotNextReturnsConflict() throws Exception {
        String id = createRent("2026-03-31");

        mockMvc.perform(post("/api/recurring-items/" + id + "/occurrences/2026-04-30/complete"))
                .andExpect(status().isConflict());

        assertEquals(0, transactions.count());
    }
}
