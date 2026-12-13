package com.budgetbuddy.recurring;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Paid or received occurrences of recurring items: they appear in the booking
 * list, "paid" can be undone for the latest one, and deleting the item keeps
 * them as normal bookings.
 */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:paid-occurrences;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class PaidOccurrencesIntegrationTest {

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

    /** Rent on the 31st, so short months show whether the intended day is kept. */
    private String createRent() throws Exception {
        return JsonPath.read(
                mockMvc.perform(post("/api/recurring-items")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"description":"Miete","amount":450.00,"category":"Wohnen","type":"EXPENSE","nextOccurrenceDate":"2026-01-31"}
                                        """))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();
    }

    private void complete(String id, String date) throws Exception {
        mockMvc.perform(post("/api/recurring-items/" + id + "/occurrences/" + date + "/complete"))
                .andExpect(status().isOk());
    }

    @Test
    void paidOccurrencesAppearInTheBookingListMarkedAsRecurring() throws Exception {
        String id = createRent();
        complete(id, "2026-01-31");
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Billa","amount":20.00,"category":"Lebensmittel","type":"EXPENSE","transactionDate":"2026-01-10"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/transactions").param("month", "2026-01"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].description", is("Miete")))
                .andExpect(jsonPath("$[0].recurringItemId", is(Integer.parseInt(id))))
                .andExpect(jsonPath("$[0].occurrenceDate", is("2026-01-31")))
                .andExpect(jsonPath("$[1].description", is("Billa")))
                .andExpect(jsonPath("$[1].recurringItemId", nullValue()));
    }

    @Test
    void undoingTheLatestPaymentReopensItAndKeepsTheIntendedDay() throws Exception {
        String id = createRent();
        complete(id, "2026-01-31");
        complete(id, "2026-02-28");

        // The earlier payment cannot be undone while a later one exists.
        mockMvc.perform(delete("/api/recurring-items/" + id + "/occurrences/2026-01-31/complete"))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/recurring-items/" + id + "/occurrences/2026-02-28/complete"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/recurring-items"))
                .andExpect(jsonPath("$[0].nextOccurrenceDate", is("2026-02-28")));
        mockMvc.perform(get("/api/overview").param("month", "2026-02"))
                .andExpect(jsonPath("$.estimatedBalance", is(550.00)))
                .andExpect(jsonPath("$.plannedOccurrences", hasSize(1)));

        // Paying again works, and the next occurrence returns to the 31st.
        complete(id, "2026-02-28");
        mockMvc.perform(get("/api/recurring-items"))
                .andExpect(jsonPath("$[0].nextOccurrenceDate", is("2026-03-31")));
        assertEquals(2, transactions.count());
    }

    @Test
    void undoingAnOccurrenceThatWasNotPaidReturnsNotFound() throws Exception {
        String id = createRent();

        mockMvc.perform(delete("/api/recurring-items/" + id + "/occurrences/2026-01-31/complete"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/recurring-items/999999/occurrences/2026-01-31/complete"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletingTheItemKeepsPaidOccurrencesAsNormalBookings() throws Exception {
        String id = createRent();
        complete(id, "2026-01-31");

        mockMvc.perform(delete("/api/recurring-items/" + id))
                .andExpect(status().isNoContent());

        CompletedTransaction kept = transactions.findAll().get(0);
        assertNull(kept.getRecurringItemId());
        assertNull(kept.getOccurrenceDate());
        mockMvc.perform(get("/api/overview").param("month", "2026-01"))
                .andExpect(jsonPath("$.estimatedBalance", is(550.00)));
        // It can now be edited and deleted like any other booking.
        mockMvc.perform(put("/api/transactions/" + kept.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Miete Jänner","amount":460.00,"category":"Wohnen","type":"EXPENSE","transactionDate":"2026-01-31"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/transactions/" + kept.getId()))
                .andExpect(status().isNoContent());
        assertEquals(0, transactions.count());
    }

    @Test
    void bookingOfADeletedItemFromOlderDataCanBeManagedNormally() throws Exception {
        // Simulates a booking that still points to an item deleted before this fix.
        RecurringItem item = recurringItems.save(new RecurringItem(
                "Alt", new BigDecimal("400.00"), "Wohnen", TransactionType.EXPENSE, LocalDate.parse("2026-01-05")));
        CompletedTransaction linked = transactions.save(new CompletedTransaction(item, LocalDate.parse("2026-01-05")));
        recurringItems.deleteById(item.getId());

        mockMvc.perform(delete("/api/transactions/" + linked.getId()))
                .andExpect(status().isNoContent());
        assertEquals(0, transactions.count());
    }

    @Test
    void recurringItemsNeedACategoryFromTheList() throws Exception {
        mockMvc.perform(post("/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Gehalt","amount":100.00,"category":"","type":"INCOME","nextOccurrenceDate":"2026-01-31"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category", is("Bitte wähle eine Kategorie.")));
        mockMvc.perform(post("/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Gehalt","amount":100.00,"category":"Wohnen","type":"INCOME","nextOccurrenceDate":"2026-01-31"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category", is("Bitte wähle eine Kategorie aus der Liste.")));
        assertEquals(0, recurringItems.count());
    }
}
