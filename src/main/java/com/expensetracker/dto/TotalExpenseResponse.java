package com.expensetracker.dto;

public class TotalExpenseResponse {
    private String category;
    private double total;
    private long count;

    public TotalExpenseResponse(String category, double total, long count) {
        this.category = category;
        this.total = total;
        this.count = count;
    }

    public String getCategory() {
        return category;
    }

    public double getTotal() {
        return total;
    }

    public long getCount() {
        return count;
    }
}
