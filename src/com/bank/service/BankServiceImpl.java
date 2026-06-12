package com.bank.service;

import com.bank.model.*;
import com.bank.repository.DatabaseManager;

import java.util.List;
import java.util.Random;

public class BankServiceImpl implements BankService {
    private final List<Account> accounts;
    private final Random random = new Random();

    public BankServiceImpl() {
        this.accounts = DatabaseManager.loadAccounts();
    }

    private synchronized String generateUniqueAccountNumber() {
        while (true) {
            StringBuilder sb = new StringBuilder();
            // Generate a 10-digit number starting with a non-zero digit
            sb.append(random.nextInt(9) + 1);
            for (int i = 0; i < 9; i++) {
                sb.append(random.nextInt(10));
            }
            String accNum = sb.toString();
            
            // Verify uniqueness
            boolean exists = false;
            for (Account acc : accounts) {
                if (acc.getAccountNumber().equals(accNum)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                return accNum;
            }
        }
    }

    private void validateCommonFields(String holderName, String email, String phone, String pin) throws Exception {
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new Exception("Account holder name cannot be empty.");
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new Exception("Invalid email address format.");
        }
        if (phone == null || !phone.matches("^\\+?[0-9\\-\\s]{7,15}$")) {
            throw new Exception("Invalid phone number format (7-15 digits).");
        }
        if (pin == null || !pin.matches("^\\d{4}$")) {
            throw new Exception("PIN must be exactly 4 digits.");
        }
    }

    @Override
    public synchronized Account createAccount(String holderName, String email, String phone, String pin, AccountType type, double initialBalance) throws Exception {
        validateCommonFields(holderName, email, phone, pin);
        
        double minOpening = (type == AccountType.SAVINGS) ? 100.0 : 500.0;
        if (initialBalance < minOpening) {
            throw new Exception(String.format("Initial deposit of $%.2f is below the minimum required for %s accounts ($%.2f).", 
                initialBalance, type, minOpening));
        }

        String accountNumber = generateUniqueAccountNumber();
        Account newAccount = new Account(accountNumber, holderName, email, phone, pin, type, initialBalance);
        accounts.add(newAccount);
        DatabaseManager.saveAccounts(accounts);
        return newAccount;
    }

    @Override
    public synchronized Account authenticate(String accountNumber, String pin) {
        Account acc = getAccount(accountNumber);
        if (acc != null && acc.verifyPin(pin)) {
            return acc;
        }
        return null;
    }

    @Override
    public synchronized boolean deposit(String accountNumber, double amount) throws Exception {
        if (amount <= 0) {
            throw new Exception("Deposit amount must be positive.");
        }
        Account acc = getAccount(accountNumber);
        if (acc == null) {
            throw new Exception("Account not found.");
        }
        if (acc.getStatus() == AccountStatus.BLOCKED) {
            throw new Exception("Account is blocked. Please contact admin.");
        }

        acc.setBalance(acc.getBalance() + amount);
        acc.addTransaction(new Transaction(TransactionType.DEPOSIT, amount, null, "Deposited cash"));
        
        return DatabaseManager.saveAccounts(accounts);
    }

    @Override
    public synchronized boolean withdraw(String accountNumber, double amount, String pin) throws Exception {
        if (amount <= 0) {
            throw new Exception("Withdrawal amount must be positive.");
        }
        Account acc = getAccount(accountNumber);
        if (acc == null) {
            throw new Exception("Account not found.");
        }
        if (acc.getStatus() == AccountStatus.BLOCKED) {
            throw new Exception("Account is blocked. Please contact admin.");
        }
        if (!acc.verifyPin(pin)) {
            throw new Exception("Incorrect PIN.");
        }

        double minBalance = (acc.getAccountType() == AccountType.SAVINGS) ? 100.0 : 0.0;
        if (acc.getBalance() - amount < minBalance) {
            throw new Exception(String.format("Insufficient funds. %s accounts must maintain a minimum balance of $%.2f.", 
                acc.getAccountType(), minBalance));
        }

        acc.setBalance(acc.getBalance() - amount);
        acc.addTransaction(new Transaction(TransactionType.WITHDRAW, amount, null, "Withdrew cash"));

        return DatabaseManager.saveAccounts(accounts);
    }

    @Override
    public synchronized boolean transfer(String senderAccountNumber, String receiverAccountNumber, double amount, String pin) throws Exception {
        if (amount <= 0) {
            throw new Exception("Transfer amount must be positive.");
        }
        if (senderAccountNumber.equals(receiverAccountNumber)) {
            throw new Exception("Cannot transfer to the same account.");
        }

        Account sender = getAccount(senderAccountNumber);
        Account receiver = getAccount(receiverAccountNumber);

        if (sender == null) {
            throw new Exception("Sender account not found.");
        }
        if (receiver == null) {
            throw new Exception("Recipient account not found.");
        }
        if (sender.getStatus() == AccountStatus.BLOCKED) {
            throw new Exception("Your account is blocked.");
        }
        if (receiver.getStatus() == AccountStatus.BLOCKED) {
            throw new Exception("Recipient account is blocked.");
        }
        if (!sender.verifyPin(pin)) {
            throw new Exception("Incorrect PIN.");
        }

        double minBalance = (sender.getAccountType() == AccountType.SAVINGS) ? 100.0 : 0.0;
        if (sender.getBalance() - amount < minBalance) {
            throw new Exception(String.format("Insufficient funds. %s accounts must maintain a minimum balance of $%.2f.", 
                sender.getAccountType(), minBalance));
        }

        // Perform Transfer
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        sender.addTransaction(new Transaction(
            TransactionType.TRANSFER_OUT, 
            amount, 
            receiverAccountNumber, 
            "Transfer to " + receiver.getHolderName() + " (A/C: " + receiverAccountNumber + ")"
        ));

        receiver.addTransaction(new Transaction(
            TransactionType.TRANSFER_IN, 
            amount, 
            senderAccountNumber, 
            "Transfer from " + sender.getHolderName() + " (A/C: " + senderAccountNumber + ")"
        ));

        return DatabaseManager.saveAccounts(accounts);
    }

    @Override
    public synchronized List<Account> getAllAccounts() {
        return accounts;
    }

    @Override
    public synchronized Account getAccount(String accountNumber) {
        for (Account acc : accounts) {
            if (acc.getAccountNumber().equals(accountNumber)) {
                return acc;
            }
        }
        return null;
    }

    @Override
    public synchronized boolean toggleAccountStatus(String accountNumber) throws Exception {
        Account acc = getAccount(accountNumber);
        if (acc == null) {
            throw new Exception("Account not found.");
        }
        AccountStatus current = acc.getStatus();
        AccountStatus next = (current == AccountStatus.ACTIVE) ? AccountStatus.BLOCKED : AccountStatus.ACTIVE;
        acc.setStatus(next);
        return DatabaseManager.saveAccounts(accounts);
    }

    @Override
    public synchronized boolean changePin(String accountNumber, String oldPin, String newPin) throws Exception {
        Account acc = getAccount(accountNumber);
        if (acc == null) {
            throw new Exception("Account not found.");
        }
        if (!acc.verifyPin(oldPin)) {
            throw new Exception("Incorrect current PIN.");
        }
        if (newPin == null || !newPin.matches("^\\d{4}$")) {
            throw new Exception("New PIN must be exactly 4 digits.");
        }
        acc.setPin(newPin);
        return DatabaseManager.saveAccounts(accounts);
    }
}
