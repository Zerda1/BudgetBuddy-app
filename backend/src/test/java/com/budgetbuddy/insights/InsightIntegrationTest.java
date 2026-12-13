package com.budgetbuddy.insights;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.recurring.CompletedTransaction;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemRepository;
import com.budgetbuddy.recurring.TransactionType;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Hints for recurring payments and unusual spending (#8). */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:insights;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class InsightIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CompletedTransactionRepository transactions;

    @Autowired
    private RecurringItemRepository recurringItems;

    @Autowired
    private InsightDismissalRepository dismissals;

    @BeforeEach
    void clearData() {
        transactions.deleteAll();
        recurringItems.deleteAll();
        dismissals.deleteAll();
    }

    @Test
    void explainsWhenThereIsLessThanTwoMonthsOfData() throws Exception {
        expense("Kino", "15.00", "Freizeit", "2026-03-05");

        mockMvc.perform(get("/api/insights").param("month", "2026-03"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enoughData", is(false)))
                .andExpect(jsonPath("$.recurringPayments", hasSize(0)))
                .andExpect(jsonPath("$.unusualSpending", hasSize(0)));
    }

    @Test
    void detectsMonthlyPaymentThatIsNotSetUpAsRecurringItem() throws Exception {
        expense("Spotify Premium", "10.99", "Abos", "2026-01-15");
        expense("Spotify Premium", "10.99", "Abos", "2026-02-14");
        expense("SPOTIFY premium", "11.49", "Abos", "2026-03-15");
        // Similar description, but amounts and intervals do not fit.
        expense("Billa", "12.00", "Lebensmittel", "2026-03-01");
        expense("Billa", "80.00", "Lebensmittel", "2026-03-03");
        expense("Billa", "35.00", "Lebensmittel", "2026-03-20");

        mockMvc.perform(get("/api/insights").param("month", "2026-03"))
                .andExpect(jsonPath("$.enoughData", is(true)))
                .andExpect(jsonPath("$.recurringPayments", hasSize(1)))
                .andExpect(jsonPath("$.recurringPayments[0].description", is("SPOTIFY premium")))
                .andExpect(jsonPath("$.recurringPayments[0].occurrences", is(3)))
                .andExpect(jsonPath("$.recurringPayments[0].typicalAmount", is(10.99)))
                .andExpect(jsonPath("$.recurringPayments[0].lastDate", is("2026-03-15")));
    }

    @Test
    void noRecurringHintWhenItemAlreadyExists() throws Exception {
        mockMvc.perform(post("/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Spotify Premium","amount":10.99,"category":"Abos","type":"EXPENSE","nextOccurrenceDate":"2026-04-15"}
                                """))
                .andExpect(status().isOk());
        expense("Spotify Premium", "10.99", "Abos", "2026-01-15");
        expense("Spotify Premium", "10.99", "Abos", "2026-02-15");
        expense("Spotify Premium", "10.99", "Abos", "2026-03-15");

        mockMvc.perform(get("/api/insights").param("month", "2026-03"))
                .andExpect(jsonPath("$.recurringPayments", hasSize(0)));
    }

    @Test
    void flagsCategoryWithMoreThanThirtyPercentAndTwentyEuroIncrease() throws Exception {
        expense("Restaurant", "50.00", "Freizeit", "2026-02-10");
        expense("Restaurant", "80.00", "Freizeit", "2026-03-10");
        // +40 %, but only 4 € more: not unusual.
        expense("Bus", "10.00", "Mobilität", "2026-02-10");
        expense("Bus", "14.00", "Mobilität", "2026-03-10");
        // +20 %: not unusual.
        expense("Billa", "200.00", "Lebensmittel", "2026-02-10");
        expense("Billa", "240.00", "Lebensmittel", "2026-03-10");

        mockMvc.perform(get("/api/insights").param("month", "2026-03"))
                .andExpect(jsonPath("$.unusualSpending", hasSize(1)))
                .andExpect(jsonPath("$.unusualSpending[0].category", is("Freizeit")))
                .andExpect(jsonPath("$.unusualSpending[0].increasePercent", is(60)))
                .andExpect(jsonPath("$.unusualSpending[0].previousMonth", is(50.00)));
    }

    @Test
    void dismissedHintIsNotShownAgain() throws Exception {
        expense("Restaurant", "50.00", "Freizeit", "2026-02-10");
        expense("Restaurant", "80.00", "Freizeit", "2026-03-10");

        mockMvc.perform(post("/api/insights/dismissals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"key\":\"spending:Freizeit:2026-03\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/insights").param("month", "2026-03"))
                .andExpect(jsonPath("$.unusualSpending", hasSize(0)));
    }

    @Test
    void dismissWithoutKeyIsRejected() throws Exception {
        mockMvc.perform(post("/api/insights/dismissals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"key\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    private void expense(String description, String amount, String category, String date) {
        transactions.save(new CompletedTransaction(
                description, new BigDecimal(amount), category, TransactionType.EXPENSE, LocalDate.parse(date)));
    }
}
