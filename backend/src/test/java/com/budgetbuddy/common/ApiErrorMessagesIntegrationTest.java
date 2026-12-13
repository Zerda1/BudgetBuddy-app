package com.budgetbuddy.common;

import com.budgetbuddy.BudgetBuddyApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Broken requests are answered with a readable German message, not a technical one. */
@SpringBootTest(
        classes = BudgetBuddyApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:api-errors;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc
class ApiErrorMessagesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unreadableBodyGetsAGermanMessage() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":"zehn","type":"EXPENSE","transactionDate":"2026-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", startsWith("Die Eingaben konnten nicht gelesen werden")));
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":10,"type":"GESCHENK","transactionDate":"2026-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", startsWith("Die Eingaben konnten nicht gelesen werden")));
    }

    @Test
    void wrongParameterFormatGetsAGermanMessage() throws Exception {
        mockMvc.perform(get("/api/overview").param("month", "Dezember"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", startsWith("Ein Wert in der Anfrage hat das falsche Format")));
        mockMvc.perform(get("/api/categories/suggestion"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", startsWith("In der Anfrage fehlt die Angabe")));
    }
}
