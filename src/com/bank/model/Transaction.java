package com.bank.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final TransactionType type;
    private final double amount;
    private final LocalDateTime timestamp;
    private final String targetAccountNumber;
    private final String description;

    public Transaction(TransactionType type, double amount, String targetAccountNumber, String description) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase(); // Short readable UUID
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.targetAccountNumber = targetAccountNumber;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getTargetAccountNumber() {
        return targetAccountNumber;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: $%.2f - %s (%s)", 
            timestamp.toString().substring(0, 19).replace('T', ' '), 
            type, amount, description, id);
    }
}
