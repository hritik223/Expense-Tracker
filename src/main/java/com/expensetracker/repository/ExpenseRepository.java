package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

@Repository
public class ExpenseRepository {

    @Value("${expense.data.file:data/expenses.json}")
    private String dataFilePath;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);

    private final ReentrantLock lock = new ReentrantLock();
    private final AtomicLong idCounter = new AtomicLong(0);

    @PostConstruct
    public void init() {
        File file = new File(dataFilePath);
        try {
            if (!file.exists()) {
                File parent = file.getParentFile();
                if (parent != null) {
                    parent.mkdirs();
                }
                objectMapper.writeValue(file, new ArrayList<Expense>());
            }
            // Prime the id counter based on existing data
            List<Expense> existing = readAll();
            long maxId = existing.stream().mapToLong(Expense::getId).max().orElse(0);
            idCounter.set(maxId);
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize expense data file: " + e.getMessage(), e);
        }
    }

    private List<Expense> readAll() {
        try {
            File file = new File(dataFilePath);
            if (!file.exists() || file.length() == 0) {
                return new ArrayList<>();
            }
            Expense[] expenses = objectMapper.readValue(file, Expense[].class);
            List<Expense> list = new ArrayList<>();
            for (Expense e : expenses) {
                list.add(e);
            }
            return list;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read expense data file: " + e.getMessage(), e);
        }
    }

    private void writeAll(List<Expense> expenses) {
        try {
            objectMapper.writeValue(new File(dataFilePath), expenses);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write expense data file: " + e.getMessage(), e);
        }
    }

    public List<Expense> findAll() {
        lock.lock();
        try {
            return readAll();
        } finally {
            lock.unlock();
        }
    }

    public Optional<Expense> findById(Long id) {
        lock.lock();
        try {
            return readAll().stream()
                    .filter(e -> e.getId().equals(id))
                    .findFirst();
        } finally {
            lock.unlock();
        }
    }

    public Expense save(Expense expense) {
        lock.lock();
        try {
            List<Expense> all = readAll();
            if (expense.getId() == null) {
                expense.setId(idCounter.incrementAndGet());
                all.add(expense);
            } else {
                all.removeIf(e -> e.getId().equals(expense.getId()));
                all.add(expense);
            }
            writeAll(all);
            return expense;
        } finally {
            lock.unlock();
        }
    }

    public boolean deleteById(Long id) {
        lock.lock();
        try {
            List<Expense> all = readAll();
            boolean removed = all.removeIf(e -> e.getId().equals(id));
            if (removed) {
                writeAll(all);
            }
            return removed;
        } finally {
            lock.unlock();
        }
    }
}
