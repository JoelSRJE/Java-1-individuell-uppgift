package com.example.financialapplication.Services;

import com.example.financialapplication.Models.Transaction;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileService {
    private static final String FILE_PATH = "transactions.txt";

    public void saveTransactions(List<Transaction> transactions) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_PATH))) {
            for (Transaction transaction : transactions) {
                String line = String.format(
                        transaction.getId() + ","
                        + transaction.isIncome() + ","
                        + transaction.getAmount() + ","
                        + transaction.getDescription() + ","
                        + transaction.getDate());
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException exception) {
            System.out.println("Failed to save transactions: " + exception.getMessage());
        }
    }

    public List<Transaction> loadTransactions() {
        List<Transaction> transactions = new ArrayList<>();

        if (!Files.exists(Paths.get(FILE_PATH))) {
            return transactions;
        }

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length != 5) {
                    continue;
                }

                int id = Integer.parseInt(parts[0]);
                boolean isIncome = Boolean.parseBoolean(parts[1]);
                double amount = Double.parseDouble(parts[2]);
                String description = parts[3];
                LocalDate date = LocalDate.parse(parts[4]);

                Transaction transaction = new Transaction(id, isIncome, amount, description, date);
                transactions.add(transaction);
            }
        } catch (IOException exception) {
            System.out.println("Failed to load transactions: " + exception.getMessage());
        }
        return transactions;
    }
}
