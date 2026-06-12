package com.bank.repository;

import com.bank.model.Account;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DATA_DIR = "data";
    private static final String FILE_PATH = DATA_DIR + "/bank_data.ser";

    @SuppressWarnings("unchecked")
    public static synchronized List<Account> loadAccounts() {
        File dataFile = new File(FILE_PATH);
        if (!dataFile.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(dataFile))) {
            return (List<Account>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Warning: Could not load accounts from database. Starting with empty list. Error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static synchronized boolean saveAccounts(List<Account> accounts) {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            boolean created = dataDir.mkdirs();
            if (!created) {
                System.err.println("Error: Failed to create database directory: " + DATA_DIR);
                return false;
            }
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(accounts);
            return true;
        } catch (IOException e) {
            System.err.println("Error: Failed to write accounts data to " + FILE_PATH + ". Error: " + e.getMessage());
            return false;
        }
    }
}
