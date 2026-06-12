package com.bank.model;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String accountNumber;
    private String holderName;
    private String email;
    private String phone;
    private String pinHash;
    private double balance;
    private AccountType accountType;
    private AccountStatus status;
    private final List<Transaction> transactions;
    private final LocalDateTime createdAt;

    public Account(String accountNumber, String holderName, String email, String phone, String pin, AccountType accountType, double initialBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.email = email;
        this.phone = phone;
        this.pinHash = hashPin(pin);
        this.balance = initialBalance;
        this.accountType = accountType;
        this.status = AccountStatus.ACTIVE;
        this.transactions = new ArrayList<>();
        this.createdAt = LocalDateTime.now();

        // Record initial deposit transaction if any
        if (initialBalance > 0) {
            addTransaction(new Transaction(TransactionType.DEPOSIT, initialBalance, null, "Initial deposit on account opening"));
        }
    }

    public static String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(pin.getBytes());
            StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // Fallback in case SHA-256 is unavailable
            return String.valueOf(pin.hashCode());
        }
    }

    public boolean verifyPin(String pin) {
        return this.pinHash.equals(hashPin(pin));
    }

    public void setPin(String newPin) {
        this.pinHash = hashPin(newPin);
    }

    // Getters and Setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
