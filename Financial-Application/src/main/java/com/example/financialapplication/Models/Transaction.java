package com.example.financialapplication.Models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static int ID_COUNTER = 0;

    private int id;
    private double amount;
    private String description;
    private LocalDate date;
    private boolean isIncome;

    // Constructor for new transaction
    public Transaction(boolean isIncome, double amount, String description, LocalDate date) {
        this.id = ID_COUNTER++;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.isIncome = isIncome;
    }

    // Constructor for load/save
    public Transaction(int id, boolean isIncome, double amount, String description, LocalDate date) {
        this.id = id;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.isIncome = isIncome;
    }

    public static void setID_COUNTER(int newCounter) {
        ID_COUNTER = newCounter;
    }

    public int getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isIncome() {
        return isIncome;
    }

    @Override
    public String toString() {
        return "| #"+ id + (isIncome ? " | Income | " : " | Expense | ") +  "Amount: " + amount + " | Description: " + description + " | Date: " + this.date.format(DATE_FORMATTER);
    }
}
