package com.example.financialapplication.Models;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private double balance;
    private double totalIncomes;
    private double totalExpenses;
    private List<Transaction> transactions = new ArrayList<>();

    public Account(double balance) {
        this.balance = balance;
        this.transactions = new ArrayList<>();

        totalIncomes = 0;
        totalExpenses = 0;

        for (Transaction transaction : transactions) {
            if (transaction.isIncome()) {
                totalIncomes += transaction.getAmount();
            } else {
                totalExpenses += transaction.getAmount();
            }
        }
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);

        if (transaction.isIncome()) {
            balance += transaction.getAmount();
            totalIncomes += transaction.getAmount();
        } else {
            balance -= transaction.getAmount();
            totalExpenses += transaction.getAmount();
        }
    }

    public boolean deleteTransaction(int id) {
        for (Transaction transaction : transactions) {
            if (transaction.getId() == id) {
                transactions.remove(transaction);

                if (transaction.isIncome()) {
                    balance -= transaction.getAmount();
                    totalIncomes -= transaction.getAmount();
                } else {
                    balance += transaction.getAmount();
                    totalExpenses -= transaction.getAmount();
                }
                return true;
            }
        }

        return false;
    }

    public double getBalance() {
        return balance;
    }

    public double getTotalExpenses() {
        return totalExpenses;
    }

    public double getTotalIncome() {
        return totalIncomes;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;

        balance = 0;
        totalIncomes = 0;
        totalExpenses = 0;

        for (Transaction transaction : transactions) {
            if (transaction.isIncome()) {
                balance += transaction.getAmount();
                totalIncomes += transaction.getAmount();
            } else {
                balance -= transaction.getAmount();
                totalExpenses += transaction.getAmount();
            }
        }
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }
}
