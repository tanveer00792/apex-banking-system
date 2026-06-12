package com.bank.service;

import com.bank.model.Account;
import com.bank.model.AccountType;
import java.util.List;

public interface BankService {
    Account createAccount(String holderName, String email, String phone, String pin, AccountType type, double initialBalance) throws Exception;
    Account authenticate(String accountNumber, String pin);
    boolean deposit(String accountNumber, double amount) throws Exception;
    boolean withdraw(String accountNumber, double amount, String pin) throws Exception;
    boolean transfer(String senderAccountNumber, String receiverAccountNumber, double amount, String pin) throws Exception;
    List<Account> getAllAccounts();
    Account getAccount(String accountNumber);
    boolean toggleAccountStatus(String accountNumber) throws Exception;
    boolean changePin(String accountNumber, String oldPin, String newPin) throws Exception;
}
