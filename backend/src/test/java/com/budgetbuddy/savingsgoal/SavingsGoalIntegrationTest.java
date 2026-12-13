package com.budgetbuddy.savingsgoal;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.openingbalance.OpeningBalanceRepository;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import com.budgetbuddy.recurring.RecurringItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Savings goals (#25). "Today" is fixed to 15 January 2099 so that the
 * monthly amount needed is predictable; target dates lie after that.
 */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:savings;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
@Import(SavingsGoalIntegrationTest.FixedClock.class)
class SavingsGoalIntegrationTest {

    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2099-01-15T10:00:00Z"), ZoneOffset.UTC);
        }
    }

    private static final String LAPTOP = """
            {"name":"Laptop","targetAmount":1200.00,"targetDate":"2099-07-31"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SavingsGoalRepository goals;

    @Autowired
    private CompletedTransactionRepository transactions;

    @Autowired
    private RecurringItemRepository recurringItems;

    @Autowired
    private OpeningBalanceRepository openingBalances;

    @BeforeEach
    void clearData() {
        goals.deleteAll();
        transactions.deleteAll();
        recurringItems.deleteAll();
        openingBalances.deleteAll();
    }

    private String createLaptopGoal() throws Exception {
        return com.jayway.jsonpath.JsonPath.read(
                mockMvc.perform(post("/api/savings-goals").contentType(MediaType.APPLICATION_JSON).content(LAPTOP))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString(),
                "$.id"
        ).toString();
    }

    @Test
    void createsGoalAndShowsMonthlyAmountNeeded() throws Exception {
        mockMvc.perform(post("/api/savings-goals").contentType(MediaType.APPLICATION_JSON).content(LAPTOP))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Laptop")))
                .andExpect(jsonPath("$.savedAmount", is(0)))
                .andExpect(jsonPath("$.progressPercent", is(0)))
                // January to July 2099 = 6 months: 1200 / 6
                .andExpect(jsonPath("$.monthlyAmountNeeded", is(200.00)))
                .andExpect(jsonPath("$.reached", is(false)));

        mockMvc.perform(get("/api/savings-goals"))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void monthlyAmountIsRoundedUpToWholeCents() throws Exception {
        mockMvc.perform(post("/api/savings-goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Urlaub","targetAmount":100.00,"targetDate":"2099-04-01"}
                                """))
                .andExpect(jsonPath("$.monthlyAmountNeeded", is(33.34)));
    }

    @Test
    void rejectsInvalidGoalsWithoutSaving() throws Exception {
        mockMvc.perform(post("/api/savings-goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","targetAmount":0,"targetDate":"2000-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").isString())
                .andExpect(jsonPath("$.errors.targetAmount").isString())
                .andExpect(jsonPath("$.errors.targetDate").isString());
        mockMvc.perform(post("/api/savings-goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Zu genau","targetAmount":"10.001","targetDate":"2099-07-31"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.targetAmount").isString());

        assertTrue(goals.findAll().isEmpty());
    }

    @Test
    void editsGoal() throws Exception {
        String id = createLaptopGoal();

        mockMvc.perform(put("/api/savings-goals/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Neuer Laptop","targetAmount":600.00,"targetDate":"2099-04-30"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Neuer Laptop")))
                .andExpect(jsonPath("$.monthlyAmountNeeded", is(200.00)));
    }

    @Test
    void editRejectsPastDateAndUnknownGoal() throws Exception {
        String id = createLaptopGoal();

        mockMvc.perform(put("/api/savings-goals/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Laptop","targetAmount":1200.00,"targetDate":"2001-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.targetDate").isString());
        mockMvc.perform(put("/api/savings-goals/999999").contentType(MediaType.APPLICATION_JSON).content(LAPTOP))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletesGoal() throws Exception {
        String id = createLaptopGoal();

        mockMvc.perform(delete("/api/savings-goals/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/savings-goals/" + id)).andExpect(status().isNotFound());

        assertTrue(goals.findAll().isEmpty());
    }

    @Test
    void contributionsShowProgressAndLowerMonthlyAmount() throws Exception {
        String id = createLaptopGoal();

        mockMvc.perform(post("/api/savings-goals/" + id + "/contributions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":300.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.savedAmount", is(300.00)))
                .andExpect(jsonPath("$.remainingAmount", is(900.00)))
                .andExpect(jsonPath("$.progressPercent", is(25)))
                .andExpect(jsonPath("$.monthlyAmountNeeded", is(150.00)));

        mockMvc.perform(post("/api/savings-goals/" + id + "/contributions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":1000.00}
                                """))
                .andExpect(jsonPath("$.progressPercent", is(100)))
                .andExpect(jsonPath("$.reached", is(true)))
                .andExpect(jsonPath("$.monthlyAmountNeeded", is(0.0)));
    }

    @Test
    void rejectsInvalidContributionAndUnknownGoal() throws Exception {
        String id = createLaptopGoal();

        mockMvc.perform(post("/api/savings-goals/" + id + "/contributions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").isString());
        mockMvc.perform(post("/api/savings-goals/999999/contributions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":10}
                                """))
                .andExpect(status().isNotFound());

        assertEquals(0, BigDecimal.ZERO.compareTo(goals.findAll().get(0).getSavedAmount()));
    }

    @Test
    void overviewShowsWhetherPlannedRemainingCoversMonthlySavings() throws Exception {
        createLaptopGoal();
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":150.00,"category":"Nebenjob","type":"INCOME","transactionDate":"2099-02-05"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2099-02"))
                .andExpect(jsonPath("$.plannedRemaining", is(150.00)))
                .andExpect(jsonPath("$.savingsMonthlyNeeded", is(200.00)))
                .andExpect(jsonPath("$.savingsCovered", is(false)));

        mockMvc.perform(post("/api/recurring-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Gehalt","amount":100.00,"category":"Gehalt","type":"INCOME","nextOccurrenceDate":"2099-02-28"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/overview").param("month", "2099-02"))
                .andExpect(jsonPath("$.plannedRemaining", is(250.00)))
                .andExpect(jsonPath("$.savingsCovered", is(true)));

        // After the target month the goal no longer needs monthly savings.
        mockMvc.perform(get("/api/overview").param("month", "2099-08"))
                .andExpect(jsonPath("$.savingsMonthlyNeeded", is(0)));
    }

    @Test
    void savedAmountCanBeSetOnCreateAndCorrectedLater() throws Exception {
        String id = com.jayway.jsonpath.JsonPath.read(mockMvc.perform(post("/api/savings-goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Laptop","targetAmount":1000.00,"targetDate":"2099-11-30","savedAmount":250.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.savedAmount", is(250.00)))
                .andReturn().getResponse().getContentAsString(), "$.id").toString();

        // A wrong contribution is corrected by setting the saved amount.
        mockMvc.perform(post("/api/savings-goals/" + id + "/contributions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":5000.00}
                                """))
                .andExpect(jsonPath("$.reached", is(true)));
        mockMvc.perform(put("/api/savings-goals/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Laptop","targetAmount":1000.00,"targetDate":"2099-11-30","savedAmount":300.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.savedAmount", is(300.00)))
                .andExpect(jsonPath("$.reached", is(false)));

        // Without savedAmount the saved amount stays as it is.
        mockMvc.perform(put("/api/savings-goals/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Neuer Laptop","targetAmount":1000.00,"targetDate":"2099-11-30"}
                                """))
                .andExpect(jsonPath("$.savedAmount", is(300.00)));

        mockMvc.perform(put("/api/savings-goals/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Laptop","targetAmount":1000.00,"targetDate":"2099-11-30","savedAmount":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.savedAmount").isString());
    }
}
