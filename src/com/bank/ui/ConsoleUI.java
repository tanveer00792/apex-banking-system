package com.bank.ui;

import com.bank.model.*;
import com.bank.service.BankService;

import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final BankService bankService;
    private final Scanner scanner;

    public ConsoleUI(BankService bankService) {
        this.bankService = bankService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("===========================================");
        System.out.println("     WELCOME TO THE APEX BANKING SYSTEM    ");
        System.out.println("===========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Customer Login");
            System.out.println("2. Create New Account");
            System.out.println("3. Administrator Portal");
            System.out.println("4. Exit");
            System.out.print("Select an option (1-4): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleCustomerLogin();
                    break;
                case "2":
                    handleCreateAccount();
                    break;
                case "3":
                    handleAdminPortal();
                    break;
                case "4":
                    running = false;
                    System.out.println("\nThank you for banking with Apex Bank. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void handleCustomerLogin() {
        System.out.println("\n--- CUSTOMER LOGIN ---");
        System.out.print("Enter 10-digit Account Number: ");
        String accNum = scanner.nextLine().trim();
        System.out.print("Enter 4-digit PIN: ");
        String pin = scanner.nextLine().trim();

        Account acc = bankService.authenticate(accNum, pin);
        if (acc == null) {
            System.out.println("Error: Invalid Account Number or PIN.");
            return;
        }

        if (acc.getStatus() == AccountStatus.BLOCKED) {
            System.out.println("Error: This account is BLOCKED. Please contact an administrator.");
            return;
        }

        System.out.println("\nLogin Successful! Welcome back, " + acc.getHolderName());
        customerDashboard(accNum);
    }

    private void customerDashboard(String accNum) {
        boolean loggedIn = true;
        while (loggedIn) {
            // Fetch updated account state
            Account acc = bankService.getAccount(accNum);
            if (acc == null) {
                System.out.println("Session Error: Account no longer exists.");
                break;
            }
            if (acc.getStatus() == AccountStatus.BLOCKED) {
                System.out.println("Your session has terminated because this account has been blocked.");
                break;
            }

            System.out.println("\n===========================================");
            System.out.printf(" CUSTOMER DASHBOARD - A/C: %s\n", acc.getAccountNumber());
            System.out.printf(" Holder: %-20s Balance: $%.2f\n", acc.getHolderName(), acc.getBalance());
            System.out.printf(" Type: %-22s Status: %s\n", acc.getAccountType(), acc.getStatus());
            System.out.println("===========================================");
            System.out.println("1. Deposit Money");
            System.out.println("2. Withdraw Money");
            System.out.println("3. Transfer Money");
            System.out.println("4. View Transaction History");
            System.out.println("5. Change PIN");
            System.out.println("6. Logout");
            System.out.print("Select an option (1-6): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleDeposit(accNum);
                    break;
                case "2":
                    handleWithdraw(accNum);
                    break;
                case "3":
                    handleTransfer(accNum);
                    break;
                case "4":
                    printTransactionHistory(acc);
                    break;
                case "5":
                    handleChangePin(accNum);
                    break;
                case "6":
                    loggedIn = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void handleCreateAccount() {
        System.out.println("\n--- CREATE NEW ACCOUNT ---");
        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Email Address: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Enter 4-digit PIN: ");
        String pin = scanner.nextLine().trim();
        
        System.out.println("Account Types:");
        System.out.println("1. SAVINGS (Min opening deposit $100.00, maintains min balance $100)");
        System.out.println("2. CURRENT (Min opening deposit $500.00, maintains min balance $0)");
        System.out.print("Select Account Type (1 or 2): ");
        String typeChoice = scanner.nextLine().trim();
        AccountType type = typeChoice.equals("2") ? AccountType.CURRENT : AccountType.SAVINGS;

        System.out.print("Enter Initial Deposit Amount: $");
        double initialDeposit;
        try {
            initialDeposit = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric value for deposit.");
            return;
        }

        try {
            Account newAcc = bankService.createAccount(name, email, phone, pin, type, initialDeposit);
            System.out.println("\nSUCCESS: Account Created Successfully!");
            System.out.println("-------------------------------------------");
            System.out.println("Account Number : " + newAcc.getAccountNumber());
            System.out.println("Account Holder : " + newAcc.getHolderName());
            System.out.println("Initial Balance: $" + String.format("%.2f", newAcc.getBalance()));
            System.out.println("Please keep your Account Number and PIN secure.");
            System.out.println("-------------------------------------------");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleDeposit(String accNum) {
        System.out.print("Enter amount to deposit: $");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid amount entered.");
            return;
        }

        try {
            bankService.deposit(accNum, amount);
            System.out.println("Success: Deposit complete.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleWithdraw(String accNum) {
        System.out.print("Enter amount to withdraw: $");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid amount entered.");
            return;
        }
        System.out.print("Confirm 4-digit PIN: ");
        String pin = scanner.nextLine().trim();

        try {
            bankService.withdraw(accNum, amount, pin);
            System.out.println("Success: Withdrawal complete.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleTransfer(String senderAccNum) {
        System.out.print("Enter Recipient 10-digit Account Number: ");
        String receiverAccNum = scanner.nextLine().trim();
        System.out.print("Enter amount to transfer: $");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid amount entered.");
            return;
        }
        System.out.print("Confirm your 4-digit PIN: ");
        String pin = scanner.nextLine().trim();

        try {
            bankService.transfer(senderAccNum, receiverAccNum, amount, pin);
            System.out.println("Success: Transfer of $" + String.format("%.2f", amount) + " completed.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void printTransactionHistory(Account acc) {
        List<Transaction> transactions = acc.getTransactions();
        System.out.println("\n--- TRANSACTION HISTORY ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    private void handleChangePin(String accNum) {
        System.out.print("Enter current 4-digit PIN: ");
        String oldPin = scanner.nextLine().trim();
        System.out.print("Enter new 4-digit PIN: ");
        String newPin = scanner.nextLine().trim();

        try {
            bankService.changePin(accNum, oldPin, newPin);
            System.out.println("Success: PIN code changed successfully.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleAdminPortal() {
        System.out.println("\n--- ADMINISTRATOR ACCESS ---");
        System.out.print("Enter Admin Username: ");
        String user = scanner.nextLine().trim();
        System.out.print("Enter Admin Password: ");
        String pass = scanner.nextLine().trim();

        if (user.equals("admin") && pass.equals("admin123")) {
            System.out.println("Login Successful! Welcome to Admin Panel.");
            adminDashboard();
        } else {
            System.out.println("Error: Incorrect username or password.");
        }
    }

    private void adminDashboard() {
        boolean inAdmin = true;
        while (inAdmin) {
            System.out.println("\n===========================================");
            System.out.println("          ADMINISTRATIVE DASHBOARD         ");
            System.out.println("===========================================");
            System.out.println("1. List All Customer Accounts");
            System.out.println("2. Search for Account Details");
            System.out.println("3. Block/Unblock Customer Account");
            System.out.println("4. Exit Admin Panel");
            System.out.print("Select an option (1-4): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    listAllAccounts();
                    break;
                case "2":
                    searchAccount();
                    break;
                case "3":
                    handleToggleBlock();
                    break;
                case "4":
                    inAdmin = false;
                    System.out.println("Exiting admin dashboard.");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void listAllAccounts() {
        List<Account> accounts = bankService.getAllAccounts();
        System.out.println("\n--- ALL CUSTOMER ACCOUNTS ---");
        if (accounts.isEmpty()) {
            System.out.println("No accounts exist in the system.");
            return;
        }

        System.out.printf("%-12s | %-20s | %-12s | %-10s | %s\n", 
            "Acc Number", "Holder Name", "Type", "Balance", "Status");
        System.out.println("--------------------------------------------------------------------");
        for (Account acc : accounts) {
            System.out.printf("%-12s | %-20s | %-12s | $%-9.2f | %s\n", 
                acc.getAccountNumber(), 
                acc.getHolderName(), 
                acc.getAccountType(), 
                acc.getBalance(), 
                acc.getStatus()
            );
        }
    }

    private void searchAccount() {
        System.out.print("Enter Account Number to search: ");
        String accNum = scanner.nextLine().trim();
        Account acc = bankService.getAccount(accNum);
        if (acc == null) {
            System.out.println("Error: Account not found.");
            return;
        }

        System.out.println("\n--- ACCOUNT DETAILS ---");
        System.out.println("Account Number: " + acc.getAccountNumber());
        System.out.println("Holder Name   : " + acc.getHolderName());
        System.out.println("Email Address : " + acc.getEmail());
        System.out.println("Phone Number  : " + acc.getPhone());
        System.out.println("Account Type  : " + acc.getAccountType());
        System.out.println("Account Status: " + acc.getStatus());
        System.out.printf("Current Balance: $%.2f\n", acc.getBalance());
        System.out.println("Member Since  : " + acc.getCreatedAt().toString().substring(0, 10));
        System.out.println("Total TX Count: " + acc.getTransactions().size());
    }

    private void handleToggleBlock() {
        System.out.print("Enter Account Number to Block/Unblock: ");
        String accNum = scanner.nextLine().trim();
        Account acc = bankService.getAccount(accNum);
        if (acc == null) {
            System.out.println("Error: Account not found.");
            return;
        }

        try {
            bankService.toggleAccountStatus(accNum);
            Account updated = bankService.getAccount(accNum);
            System.out.printf("Success: Account %s status toggled to %s.\n", accNum, updated.getStatus());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
