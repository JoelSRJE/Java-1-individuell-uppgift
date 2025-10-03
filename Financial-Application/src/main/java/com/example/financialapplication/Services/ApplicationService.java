package com.example.financialapplication.Services;

import com.example.financialapplication.Models.Account;
import com.example.financialapplication.Models.Transaction;

import java.util.ArrayList;
import java.util.List;

public class ApplicationService {
    private final Account account;

    public ApplicationService(Account account) {
        this.account = account;
    }

    public void addTransaction(Transaction transaction) {
        account.addTransaction(transaction);
    }

    public boolean deleteTransaction(int id) {
        return account.deleteTransaction(id);
    }

    public double getBalance() {
        return account.getBalance();
    }

    public double getTotalExpenses() {
        return account.getTotalExpenses();
    }

    public double getTotalIncomes() {
        return account.getTotalIncome();
    }

    public void setTransactions(List<Transaction> transactions) {
        account.setTransactions(transactions);
    }

    public List<Transaction> getTransactions() {
        return account.getTransactions();
    }
}
