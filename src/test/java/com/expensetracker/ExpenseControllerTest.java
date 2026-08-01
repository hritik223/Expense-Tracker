package com.expensetracker;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldAddExpenseSuccessfully() throws Exception {
        Map<String, Object> expense = new HashMap<>();
        expense.put("title", "Pizza");
        expense.put("amount", 300);
        expense.put("category", "Food");
        expense.put("date", "2026-07-31");

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(expense)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Pizza"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void shouldRejectInvalidExpense() throws Exception {
        Map<String, Object> expense = new HashMap<>();
        expense.put("title", "");     // invalid: blank title
        expense.put("amount", -50);   // invalid: negative amount
        expense.put("category", "Food");
        expense.put("date", "2026-07-31");

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(expense)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    void shouldReturnAllExpenses() throws Exception {
        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnTotalExpense() throws Exception {
        mockMvc.perform(get("/api/expenses/total"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").exists());
    }

    @Test
    void shouldReturn404ForDeletingNonExistentExpense() throws Exception {
        mockMvc.perform(delete("/api/expenses/999999"))
                .andExpect(status().isNotFound());
    }
}
