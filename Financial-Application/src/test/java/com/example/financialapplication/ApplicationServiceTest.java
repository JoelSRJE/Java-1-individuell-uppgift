package com.example.financialapplication;

import com.example.financialapplication.Models.Account;
import com.example.financialapplication.Models.Transaction;
import com.example.financialapplication.Services.ApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ApplicationServiceTest {

    private ApplicationService applicationService;

    @BeforeEach
    void setUp() {
        Account account = new Account(0.0);
        applicationService = new ApplicationService(account);
    }

    @Test
    void addTransaction_shouldAddNewTransaction() {
        Transaction.setID_COUNTER(1);

        Transaction transaction = new Transaction(true, 250.0, "Test income", LocalDate.now());

        applicationService.addTransaction(transaction);
        List<Transaction> transactions = applicationService.getTransactions();

        assertEquals(1, transactions.size());
        assertEquals("Test income", transactions.get(0).getDescription());
        assertEquals(250.0, transactions.get(0).getAmount(), 0);
        assertTrue(transactions.get(0).isIncome());

        System.out.println("Test 1: addTransaction passed:      Added   " + transaction + " | successfully! ");
    }

    @Test
    void deleteTransaction_shouldDeleteTransaction() {
        Transaction.setID_COUNTER(1);

        Transaction transaction1 = new Transaction(true, 350.0, "Test income", LocalDate.now());
        Transaction transaction2 = new Transaction(false, 250.0, "Test expense", LocalDate.now());

        applicationService.addTransaction(transaction1);
        applicationService.addTransaction(transaction2);

        assertEquals(2, applicationService.getTransactions().size());

        boolean deleted = applicationService.deleteTransaction(1);

        assertTrue(deleted, "deleteTransaction() should return true for an existing id");
        assertEquals(1, applicationService.getTransactions().size());
        assertEquals(2, applicationService.getTransactions().get(0).getId(), "Should be ID: 2");

        System.out.println("Test 2: deleteTransaction passed:   Deleted " + transaction1 + " | successfully! ");
    }

    @Test
    void seeBalance_shouldSeeBalance() {
        Transaction.setID_COUNTER(1);

        Transaction transaction1 = new Transaction(true, 200.0, "Test income", LocalDate.now());
        Transaction transaction2 = new Transaction(false, 100.0, "Test expense", LocalDate.now());
        Transaction transaction3 = new Transaction(true, 300.0, "Test income", LocalDate.now());

        applicationService.addTransaction(transaction1);
        applicationService.addTransaction(transaction2);
        applicationService.addTransaction(transaction3);

        assertEquals(3, applicationService.getTransactions().size());
        assertEquals(400, applicationService.getBalance());
        System.out.println("Test 3: Balance: " + applicationService.getBalance());
    }

    @Test
    void getTransactions() {
        Transaction.setID_COUNTER(1);

        Transaction transaction1 = new Transaction(true, 350.0, "Test income", LocalDate.now());
        Transaction transaction2 = new Transaction(false, 250.0, "Test expense", LocalDate.now());
        Transaction transaction3 = new Transaction(true, 350.0, "Test income", LocalDate.now());
        Transaction transaction4 = new Transaction(false, 250.0, "Test expense", LocalDate.now());
        Transaction transaction5 = new Transaction(true, 350.0, "Test income", LocalDate.now());
        Transaction transaction6 = new Transaction(true, 250.0, "Test expense", LocalDate.now());

        applicationService.addTransaction(transaction1);
        applicationService.addTransaction(transaction2);
        applicationService.addTransaction(transaction3);
        applicationService.addTransaction(transaction4);
        applicationService.addTransaction(transaction5);
        applicationService.addTransaction(transaction6);

        List<Transaction> transactions = applicationService.getTransactions();

        assertEquals(6, transactions.size());

        for (Transaction transaction : transactions) {
            System.out.println("Test 4: " + transaction);
        }
    }

    @Test
    void deleteTransaction_shouldReturnFalse() {
        Transaction.setID_COUNTER(1);

        Transaction transaction1 = new Transaction(true, 350.0, "Test income", LocalDate.now());
        applicationService.addTransaction(transaction1);

        boolean deleted = applicationService.deleteTransaction(2);

        assertFalse(deleted, "deleteTransaction() should return false for an existing id");
        assertEquals(1, applicationService.getTransactions().size());

        System.out.println("Test 5: DeleteTransaction: " + deleted);
    }
}
