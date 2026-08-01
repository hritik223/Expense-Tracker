package com.expensetracker.service;

import com.expensetracker.dto.TotalExpenseResponse;
import com.expensetracker.exception.ExpenseNotFoundException;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Expense addExpense(Expense expense) {
        expense.setId(null); // id is always generated server-side
        return expenseRepository.save(expense);
    }

    public List<Expense> getExpenses(String category) {
        List<Expense> all = expenseRepository.findAll();
        if (category == null || category.isBlank()) {
            return all;
        }
        return all.stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category.trim()))
                .toList();
    }

    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
    }

    public TotalExpenseResponse calculateTotal(String category) {
        List<Expense> expenses = getExpenses(category);
        double total = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();
        String label = (category == null || category.isBlank()) ? "ALL" : category;
        return new TotalExpenseResponse(label, total, expenses.size());
    }

    public void deleteExpense(Long id) {
        boolean deleted = expenseRepository.deleteById(id);
        if (!deleted) {
            throw new ExpenseNotFoundException(id);
        }
    }
}
