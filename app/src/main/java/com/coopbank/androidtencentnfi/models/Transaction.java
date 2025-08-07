package com.coopbank.androidtencentnfi.models;

public class Transaction {
    private String date;       // e.g., "2025-08-01"
    private String description; // e.g., "Coffee Shop"
    private String amount;      // e.g., "-$5.00" or "+$200.00"
    private String status;      // e.g., "Completed", "Pending"
    private String type;        // e.g., "Debit", "Credit"

    public Transaction(String date, String description, String amount, String status, String type) {
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.status = status;
        this.type = type;
    }

    // Getters
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public String getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getType() { return type; }
}