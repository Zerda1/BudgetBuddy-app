package com.budgetbuddy.category;

import com.budgetbuddy.BudgetBuddyApplication;
import com.budgetbuddy.recurring.CompletedTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Category suggestions (#7): rules, fallback and the user's own choice. */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:categories;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class CategorySuggestionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRuleRepository rules;

    @Autowired
    private CompletedTransactionRepository transactions;

    @BeforeEach
    void clearData() {
        rules.deleteAll();
        transactions.deleteAll();
    }

    @Test
    void suggestsByKeywordAndFallsBackToOther() throws Exception {
        mockMvc.perform(get("/api/categories/suggestion").param("type", "EXPENSE").param("description", "Spotify"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("Abos")))
                .andExpect(jsonPath("$.source", is("RULE")));
        mockMvc.perform(get("/api/categories/suggestion").param("type", "EXPENSE").param("description", "Flohmarkt"))
                .andExpect(jsonPath("$.category", is("Sonstiges")))
                .andExpect(jsonPath("$.source", is("FALLBACK")));
    }

    @Test
    void remembersTheCategoryTheUserChose() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Spotify Familie","amount":17.99,"category":"Freizeit","type":"EXPENSE","transactionDate":"2026-11-03"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/categories/suggestion").param("type", "EXPENSE").param("description", "spotify familie"))
                .andExpect(jsonPath("$.category", is("Freizeit")))
                .andExpect(jsonPath("$.source", is("LEARNED")));
        // Other descriptions still use the rules.
        mockMvc.perform(get("/api/categories/suggestion").param("type", "EXPENSE").param("description", "Spotify"))
                .andExpect(jsonPath("$.category", is("Abos")));
    }

    @Test
    void csvPreviewSuggestsCategoryWhenFileHasNone() throws Exception {
        mockMvc.perform(post("/api/imports/csv/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rows":[["2026-03-01","Netflix","-12.99"],["2026-03-02","Flohmarkt","-5.00"]],
                                 "mapping":{"date":0,"description":1,"amount":2}}
                                """))
                .andExpect(jsonPath("$[0].category", is("Abos")))
                .andExpect(jsonPath("$[0].suggested", is(true)))
                .andExpect(jsonPath("$[1].category", is("Sonstiges")))
                .andExpect(jsonPath("$[1].suggested", is(true)));
    }
}
