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
import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Covers success and error cases of every endpoint in {@link RecurringItemController} (#12).
 */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:recurring;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class RecurringItemIntegrationTest {

    private static final String RENT = """
            {"description":"Miete","amount":450.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-11-01"}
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

    private String createRent() throws Exception {
        return com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/recurring-items")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(RENT))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();
    }

    @Test
    void createsMonthlyItem() throws Exception {
        mockMvc.perform(post("/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RENT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("Miete")))
                .andExpect(jsonPath("$.nextOccurrenceDate", is("2026-11-01")))
                .andExpect(jsonPath("$.active", is(true)));

        mockMvc.perform(get("/api/recurring-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount", is(450.00)));
    }

    @Test
    void createRejectsInvalidAmountsWithoutSaving() throws Exception {
        for (String amount : new String[] {"0", "\"123456789012345678\"", "\"10.123\""}) {
            mockMvc.perform(post("/api/recurring-items")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"description":"Miete","amount":%s,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-11-01"}
                                    """.formatted(amount)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.amount").isString());
        }

        assertTrue(recurringItems.findAll().isEmpty());
    }

    @Test
    void updatesItem() throws Exception {
        String id = createRent();

        mockMvc.perform(put("/api/recurring-items/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Miete neu","amount":"12345678901234567.89","category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-12-03"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("Miete neu")))
                .andExpect(jsonPath("$.nextOccurrenceDate", is("2026-12-03")));

        assertEquals(new BigDecimal("12345678901234567.89"), recurringItems.findAll().get(0).getAmount());
    }

    @Test
    void updateRejectsInvalidAmountAndUnknownItem() throws Exception {
        String id = createRent();

        mockMvc.perform(put("/api/recurring-items/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Miete","amount":-1,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-11-01"}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/recurring-items/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RENT))
                .andExpect(status().isNotFound());

        assertEquals(0, new BigDecimal("450.00").compareTo(recurringItems.findAll().get(0).getAmount()));
    }

    @Test
    void updateToAlreadyCompletedOccurrenceDateIsRejectedWithConflict() throws Exception {
        String id = createRent();
        mockMvc.perform(post("/api/recurring-items/" + id + "/occurrences/2026-11-01/complete"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/recurring-items/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Miete teurer","amount":500.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-11-01"}
                                """))
                .andExpect(status().isConflict());

        RecurringItem unchanged = recurringItems.findAll().get(0);
        assertEquals("Miete", unchanged.getDescription());
        assertEquals(LocalDate.parse("2026-12-01"), unchanged.getNextOccurrenceDate());
    }

    @Test
    void pausesAndResumesItem() throws Exception {
        String id = createRent();

        mockMvc.perform(patch("/api/recurring-items/" + id + "/active").param("value", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active", is(false)));
        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(jsonPath("$.plannedExpenses", is(0)));

        mockMvc.perform(patch("/api/recurring-items/" + id + "/active").param("value", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active", is(true)));
        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(jsonPath("$.plannedExpenses", is(450.00)));
    }

    @Test
    void pauseAndResumeOfUnknownItemReturnNotFound() throws Exception {
        mockMvc.perform(patch("/api/recurring-items/999999/active").param("value", "false"))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/recurring-items/999999/active").param("value", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletesItem() throws Exception {
        String id = createRent();

        mockMvc.perform(delete("/api/recurring-items/" + id))
                .andExpect(status().isNoContent());

        assertTrue(recurringItems.findAll().isEmpty());
    }

    @Test
    void deleteOfUnknownItemReturnsNotFound() throws Exception {
        createRent();

        mockMvc.perform(delete("/api/recurring-items/999999"))
                .andExpect(status().isNotFound());

        assertEquals(1, recurringItems.count());
    }

    @Test
    void plannedOccurrencesDoNotChangeEstimatedBalance() throws Exception {
        mockMvc.perform(put("/api/opening-balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":1000.00,"effectiveDate":"2026-10-01"}
                                """))
                .andExpect(status().isOk());
        createRent();

        mockMvc.perform(get("/api/overview").param("month", "2026-11"))
                .andExpect(jsonPath("$.plannedExpenses", is(450.00)))
                .andExpect(jsonPath("$.estimatedBalance", is(1000.00)));
    }

    @Test
    void completingOccurrenceOfUnknownItemReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/recurring-items/999999/occurrences/2026-11-01/complete"))
                .andExpect(status().isNotFound());
    }
}
