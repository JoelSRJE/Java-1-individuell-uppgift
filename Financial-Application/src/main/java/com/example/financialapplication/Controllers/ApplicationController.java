package com.example.financialapplication.Controllers;

import Services.TransactionFilterService;
import com.example.financialapplication.Models.Account;
import com.example.financialapplication.Models.Transaction;
import com.example.financialapplication.Services.ApplicationService;
import com.example.financialapplication.Services.FileService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class ApplicationController {

    // -------------------------------------------------------------------------------------------
    // Start: Setup
    // -------------------------------------------------------------------------------------------

        private static final Account account = new Account(0.0);
        private final FileService fileService = new FileService();
        private final ApplicationService applicationService = new ApplicationService(account);
        private final TransactionFilterService transactionFilterService = new TransactionFilterService();
        private boolean isFilesLoaded = false;

    // -------------------------------------------------------------------------------------------
    // End: Setup
    // -------------------------------------------------------------------------------------------

    // -------------------------------------------------------------------------------------------
    // Start: FXML from the client
    // -------------------------------------------------------------------------------------------

    // Containers
    @FXML
    private BorderPane mainContainer;
    @FXML
    private VBox menuContainer;

    // Variables/client components for all views.
    @FXML
    private Label statusLabel;
    @FXML
    private Label fileStatus;
    @FXML
    private Label loadFileStatus;

    // /com/example/financialapplication/add-transaction-view.fxml client variables
    @FXML
    private ComboBox<String> typeComboBox;
    @FXML
    private TextField amountField;
    @FXML
    private TextField descriptionField;

    // /com/example/financialapplication/see-balance-view.fxml
    @FXML
    private Label currentBalance;

    // /com/example/financialapplication/display-all-transactions-view.fxml &
    // /com/example/financialapplication/delete-transaction-view.fxml &
    @FXML
    private ListView<Transaction> transactionList;
    @FXML
    private TextField idField;

    // /com/example/financialapplication/display-expenses-view.fxml &
    // /com/example/financialapplication/display-incomes-view.fxml
    @FXML
    private ListView<String> expenseList;
    @FXML
    private Label totalExpensesLabel;
    @FXML
    private ListView<String> incomeList;
    @FXML
    private Label totalIncomesLabel;
    @FXML
    private TextField specificDate;
    @FXML
    private Label totalTransactions;


    // -------------------------------------------------------------------------------------------
    // End: FXML from the client
    // -------------------------------------------------------------------------------------------

    // -------------------------------------------------------------------------------------------
    // Start: View navigation functions
    // -------------------------------------------------------------------------------------------

    @FXML
    protected void changeToAddTransactionView() {
        loadView("/com/example/financialapplication/add-transaction-view.fxml");
    }

    @FXML
    protected  void changeToDeleteTransactionView() {
        loadView("/com/example/financialapplication/delete-transaction-view.fxml");
    }

    @FXML
    protected void changeToSeeBalanceView() {
        loadView("/com/example/financialapplication/see-balance-view.fxml");
    }

    @FXML
    protected void changeToDisplayExpensesView() {
        loadView("/com/example/financialapplication/display-expenses-view.fxml");
    }

    @FXML
    protected void changeToDisplayIncomesView() {
        loadView("/com/example/financialapplication/display-incomes-view.fxml");
    }

    @FXML
    protected void changeToDisplayAllTransactions() {
        loadView("/com/example/financialapplication/display-all-transactions-view.fxml");
    }

    @FXML
    protected void exitApplication(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("- Exit Application -");
        confirm.setHeaderText("Do you really wanna exit the application?");
        confirm.setContentText("All transactions will be saved to file before exiting.");

        if (confirm.showAndWait().filter(response -> response == ButtonType.OK).isPresent()) {
            saveTransactionsToFile();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();

            Platform.exit();
        }
    }

    @FXML
    protected void changeToMainMenu() {
        mainContainer.setCenter(menuContainer);
    }

    @FXML
    public void initialize() {
        String loadStatus = loadTransactionsFromFile();

        if (!isFilesLoaded) {
            loadStatus = loadTransactionsFromFile();
            isFilesLoaded = true;

            if (loadStatus != null) {
                if (loadStatus.startsWith("OK")) {
                    loadFileStatus.setText(loadStatus.substring(4));
                    loadFileStatus.setStyle("-fx-text-fill: green");
                } else {
                    loadFileStatus.setText(loadStatus.substring(7));
                    loadFileStatus.setStyle("-fx-text-fill: red");
                }
            }
        }

        if (applicationService.getTransactions().isEmpty()) {
            createNewTransactions();
        }

        getTransactions();
    }

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            loader.setController(this);

            Node view = loader.load();
            mainContainer.setCenter(view);

            if (fxmlFile.equals("/com/example/financialapplication/add-transaction-view.fxml")) {
                typeComboBox.getItems().clear();
                typeComboBox.getItems().addAll("Income", "Expense");
            }

            if (fxmlFile.equals("/com/example/financialapplication/delete-transaction-view.fxml")) {
                getTransactions();
            }

            if (fxmlFile.equals("/com/example/financialapplication/see-balance-view.fxml")) {
                seeBalance();
            }

            if (fxmlFile.equals("/com/example/financialapplication/display-all-transactions-view.fxml")) {
                getTransactions();
            }

        } catch (IOException exception) {
            System.out.println("An error occurred: " + exception.getMessage());
            exception.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------------------------
    // End: View navigation functions
    // -------------------------------------------------------------------------------------------

    // -------------------------------------------------------------------------------------------
    // Start: Application functions
    // -------------------------------------------------------------------------------------------

    @FXML
    protected void addTransaction() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            String description = descriptionField.getText();
            String type = typeComboBox.getValue();

            if (description == null || description.trim().isEmpty() || type == null) {
                statusLabel.setText("Error: All fields must be filled out!");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            boolean isIncome = type.equals("Income");

            Transaction newTransaction = new Transaction(isIncome, amount, description, LocalDate.now());
            applicationService.addTransaction(newTransaction);
            saveTransactionsToFile();

            statusLabel.setText("Transaction added!");
            statusLabel.setStyle("-fx-text-fill: green;");

            amountField.clear();
            descriptionField.clear();
            typeComboBox.getSelectionModel().clearSelection();
        } catch (NumberFormatException exception) {
            statusLabel.setText("Error: " + exception.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    protected void deleteTransaction() {
        try {
            int idTodelete = Integer.parseInt(idField.getText());

            boolean deleted = applicationService.deleteTransaction(idTodelete);

            if (deleted) {
                statusLabel.setText("Transaction with ID: " + idTodelete + " deleted!");
                statusLabel.setStyle("-fx-text-fill: green;");
                idField.clear();
                saveTransactionsToFile();
                getTransactions();
            } else {
                statusLabel.setText("No transaction found with ID: " + idTodelete);
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        } catch (NumberFormatException exception) {
            statusLabel.setText("Invalid ID format!");
            statusLabel.setStyle("-fx-text-fill: red;");
        }

    }

    @FXML
    protected void seeBalance() {
        double balance = applicationService.getBalance();

        if (currentBalance != null) {
            currentBalance.setText(balance + " SEK");
            currentBalance.setStyle(balance >= 0 ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        }

        double totalIncomes = applicationService.getTotalIncomes();
        double totalExpenses = applicationService.getTotalExpenses();

        if (totalIncomesLabel != null) {
            totalIncomesLabel.setText(totalIncomes + " SEK");
            totalIncomesLabel.setStyle("-fx-text-fill: green;");
        }

        if (totalExpensesLabel != null) {
            totalExpensesLabel.setText(totalExpenses + " SEK");
            totalExpensesLabel.setStyle("-fx-text-fill: red;");
        }
    }

    // Funktioner för att dela upp expenses / incomes årsvis, månadsvis, veckovis och dagvis
    // Äldst transaktion först

    // Start: Expenses
    @FXML
    protected void renderExpensesByYear() {
        if (expenseList == null) {
            return;
        }

        List<Transaction> expenses = applicationService.getTransactions().stream()
                .filter(transaction -> !transaction.isIncome())
                .collect(Collectors.toList());

        var grouped = transactionFilterService.filterByYear(expenses);

        List<Integer> sortedYears = grouped.keySet().stream()
                .sorted()
                .toList();

        List<String> renderedList = new ArrayList<>();

        int transactionCount = 0;
        double total = 0.0;

        for (Integer year : sortedYears) {
            renderedList.add(" --------------------------------------------- " + year + " --------------------------------------------- ");

            List<Transaction> transactions = grouped.get(year).stream()
                    .sorted(Comparator.comparing(Transaction::getDate).reversed())
                    .toList();

            for (Transaction transaction : transactions) {
                renderedList.add(transaction.toString());
                transactionCount++;
                total += transaction.getAmount();
            }
        }

        totalTransactions.setText(transactionCount + "x transactions");
        totalExpensesLabel.setText("Total: " + total + " SEK");
        expenseList.setItems(FXCollections.observableList(renderedList));

    }

    @FXML
    protected void renderExpensesByMonth() {
        if (expenseList == null) {
            return;
        }

        List<Transaction> expenses = applicationService.getTransactions().stream()
                .filter(transaction -> !transaction.isIncome())
                .collect(Collectors.toList());

        var grouped = transactionFilterService.filterByMonth(expenses);

        List<YearMonth> sortedMonths = grouped.keySet().stream()
                .sorted(YearMonth::compareTo)
                .toList();

        List<String> renderedList = new ArrayList<>();
        int transactionCount = 0;
        double total = 0.0;

        for (YearMonth month : sortedMonths) {
            renderedList.add(" --------------------------------------------- " + month + " --------------------------------------------- ");

            List<Transaction> transactions = grouped.get(month).stream()
                    .sorted(Comparator.comparing(Transaction::getDate).reversed())
                    .toList();

            for (Transaction transaction : transactions) {
                renderedList.add(transaction.toString());
                transactionCount++;
                total += transaction.getAmount();
            }
        }

        totalTransactions.setText(transactionCount + "x transactions");
        totalExpensesLabel.setText("Total: " + total + " SEK");
        expenseList.setItems(FXCollections.observableList(renderedList));
    }

    @FXML
    protected void renderExpensesByWeek() {
        if (expenseList == null) {
            return;
        }

        List<Transaction> expenses = applicationService.getTransactions().stream()
                .filter(transaction -> !transaction.isIncome())
                .collect(Collectors.toList());

        var grouped = transactionFilterService.filterByWeek(expenses);

        List<String> sortedWeeks = grouped.keySet().stream()
                .sorted().toList();

        List<String> renderedList = new ArrayList<>();
        int transactionCount = 0;
        double total = 0.0;

        for (String week : sortedWeeks) {
            renderedList.add(" --------------------------------------------- " + week + " --------------------------------------------- ");

            List<Transaction> transactions = grouped.get(week).stream()
                    .sorted(Comparator.comparing(Transaction::getDate).reversed())
                    .toList();

            for (Transaction transaction : transactions) {
                renderedList.add(transaction.toString());
                transactionCount++;
                total += transaction.getAmount();
            }
        }

        totalTransactions.setText(transactionCount + "x transactions");
        totalExpensesLabel.setText("Total: " + total + " SEK");
        expenseList.setItems(FXCollections.observableList(renderedList));
    }

    @FXML
    protected void renderExpensesByDay() {
        if (expenseList == null) {
            return;
        }

        List<Transaction> expenses = applicationService.getTransactions().stream()
                .filter(transaction -> !transaction.isIncome())
                .collect(Collectors.toList());

        var grouped = transactionFilterService.filterByDay(expenses);

        List<LocalDate> sortedDays = grouped.keySet().stream()
                .sorted().toList();

        List<String> renderedList = new ArrayList<>();
        int transactionCount = 0;
        double total = 0.0;

        for (LocalDate day : sortedDays) {
            renderedList.add(" --------------------------------------------- " + day + " --------------------------------------------- ");

            List<Transaction> transactions = grouped.get(day).stream()
                    .sorted(Comparator.comparing(Transaction::getDate).reversed())
                    .toList();

            for (Transaction transaction : transactions) {
                renderedList.add(transaction.toString());
                transactionCount++;
                total += transaction.getAmount();
            }
        }

        totalTransactions.setText(transactionCount + "x transactions");
        totalExpensesLabel.setText("Total: " + total + " SEK");
        expenseList.setItems(FXCollections.observableList(renderedList));
    }

    @FXML
    protected void specificExpense() {
        if (expenseList == null) {
            return;
        }

        String input = specificDate.getText();

        if (input == null || input.isEmpty()) {
            expenseList.setItems(FXCollections.observableArrayList("Please enter a date in the format: Year, Year-Month, Year-Month-Day"));
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(input.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException exception) {
            expenseList.setItems(FXCollections.observableArrayList("Please enter a valid date"));
            return;
        }

        List<Transaction> searchedExpenses = applicationService.getTransactions().stream()
                .filter(transaction -> !transaction.isIncome())
                .filter(transaction -> transaction.getDate().equals(date))
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .toList();

        if (searchedExpenses.isEmpty()) {
            expenseList.setItems(FXCollections.observableArrayList("No expenses found at: " + date));
            totalTransactions.setText("0x transactions");
            totalExpensesLabel.setText("Total: 0.00 SEK");
        } else {
            List<String> renderedList = new ArrayList<>();
            renderedList.add(" --------------------------------------------- " + date + " --------------------------------------------- ");
            renderedList.addAll(searchedExpenses.stream().map(Transaction::toString).toList());
            totalTransactions.setText(renderedList.size() - 1 + "x transactions");
            double total = searchedExpenses.stream()
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            totalExpensesLabel.setText("Total: " + total + " SEK");
            expenseList.setItems(FXCollections.observableArrayList(renderedList));
        }
    }
    // End: Expenses

    // Start: Income
    @FXML
    protected void renderIncomesByYear() {
        if (incomeList == null) {
            return;
        }

        List<Transaction> income = applicationService.getTransactions().stream()
                .filter(transaction -> transaction.isIncome())
                .collect(Collectors.toList());

        var grouped = transactionFilterService.filterByYear(income);

        List<Integer> sortedYears = grouped.keySet().stream()
                .sorted()
                .toList();

        List<String> renderedList = new ArrayList<>();
        int transactionCount = 0;
        double total = 0.0;

        for (Integer year : sortedYears) {
            renderedList.add(" --------------------------------------------- " + year + " --------------------------------------------- ");

            List<Transaction> transactions = grouped.get(year).stream()
                    .sorted(Comparator.comparing(Transaction::getDate).reversed())
                    .toList();

            for (Transaction transaction : transactions) {
                renderedList.add(transaction.toString());
                transactionCount++;
                total += transaction.getAmount();
            }
        }

        totalTransactions.setText(transactionCount + "x transactions");
        totalIncomesLabel.setText("Total: " + total + " SEK");
        incomeList.setItems(FXCollections.observableList(renderedList));
    }

    @FXML
    protected void renderIncomesByMonth() {
        if (incomeList == null) {
            return;
        }

        List<Transaction> income = applicationService.getTransactions().stream()
                .filter(transaction -> transaction.isIncome())
                .collect(Collectors.toList());

        var grouped = transactionFilterService.filterByMonth(income);

        List<YearMonth> sortedMonths = grouped.keySet().stream()
                .sorted(YearMonth::compareTo)
                .toList();

        List<String> renderedList = new ArrayList<>();
        int transactionCount = 0;
        double total = 0.0;

        for (YearMonth month : sortedMonths) {
            renderedList.add(" --------------------------------------------- " + month + " --------------------------------------------- ");

            List<Transaction> transactions = grouped.get(month).stream()
                    .sorted(Comparator.comparing(Transaction::getDate).reversed())
                    .toList();

            for (Transaction transaction : transactions) {
                renderedList.add(transaction.toString());
                transactionCount++;
                total += transaction.getAmount();
            }
        }

        totalTransactions.setText(transactionCount + "x transactions");
        totalIncomesLabel.setText("Total: " + total + " SEK");
        incomeList.setItems(FXCollections.observableList(renderedList));
    }

    @FXML
    protected void renderIncomesByWeek() {
        if (incomeList == null) {
            return;
        }

        List<Transaction> income = applicationService.getTransactions().stream()
                .filter(transaction -> transaction.isIncome())
                .collect(Collectors.toList());

        var grouped = transactionFilterService.filterByWeek(income);

        List<String> sortedWeeks = grouped.keySet().stream()
                .sorted().toList();

        List<String> renderedList = new ArrayList<>();
        int transactionCount = 0;
        double total = 0.0;


        for (String week : sortedWeeks) {
            renderedList.add(" --------------------------------------------- " + week + " --------------------------------------------- ");

            List<Transaction> transactions = grouped.get(week).stream()
                    .sorted(Comparator.comparing(Transaction::getDate).reversed())
                    .toList();

            for (Transaction transaction : transactions) {
                renderedList.add(transaction.toString());
                transactionCount++;
                total += transaction.getAmount();
            }
        }

        totalTransactions.setText(transactionCount + "x transactions");
        totalIncomesLabel.setText("Total: " + total + " SEK");
        incomeList.setItems(FXCollections.observableList(renderedList));
    }

    @FXML
    protected void renderIncomesByDay() {
        if (incomeList == null) {
            return;
        }

        List<Transaction> income = applicationService.getTransactions().stream()
                .filter(transaction -> transaction.isIncome())
                .collect(Collectors.toList());

        var grouped = transactionFilterService.filterByDay(income);

        List<LocalDate> sortedDays = grouped.keySet().stream()
                .sorted().toList();

        List<String> renderedList = new ArrayList<>();
        int transactionCount = 0;
        double total = 0.0;

        for (LocalDate day : sortedDays) {
            renderedList.add(" --------------------------------------------- " + day + " --------------------------------------------- ");

            List<Transaction> transactions = grouped.get(day).stream()
                    .sorted(Comparator.comparing(Transaction::getDate).reversed())
                    .toList();

            for (Transaction transaction : transactions) {
                renderedList.add(transaction.toString());
                transactionCount++;
                total += transaction.getAmount();
            }
        }

        totalTransactions.setText(transactionCount + "x transactions");
        totalIncomesLabel.setText("Total: " + total + " SEK");
        incomeList.setItems(FXCollections.observableList(renderedList));
    }

    @FXML
    protected void specificIncomes() {
        if (incomeList == null) {
            return;
        }

        String input = specificDate.getText();

        if (input == null || input.isEmpty()) {
            incomeList.setItems(FXCollections.observableArrayList("Please enter a date in the format: Year-Month-Day"));
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(input.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException exception) {
            incomeList.setItems(FXCollections.observableArrayList("Please enter a valid date"));
            return;
        }

        List<Transaction> searchedIncomes = applicationService.getTransactions().stream()
                .filter(transaction -> transaction.isIncome())
                .filter(transaction -> transaction.getDate().equals(date))
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .toList();

        if (searchedIncomes.isEmpty()) {
            incomeList.setItems(FXCollections.observableArrayList("No income found at: " + date));
        } else {
            List<String> renderedList = new ArrayList<>();
            renderedList.add(" --------------------------------------------- " + date + " --------------------------------------------- ");
            renderedList.addAll(searchedIncomes.stream().map(Transaction::toString).toList());

            totalTransactions.setText(renderedList.size() - 1 + "x transactions");
            double total = searchedIncomes.stream()
                            .mapToDouble(Transaction::getAmount)
                                    .sum();

            totalIncomesLabel.setText("Total: " + total + " SEK");
            incomeList.setItems(FXCollections.observableArrayList(renderedList));
        }
    }
    // End: Income

    // Funktioner för att dela upp expenses / incomes årsvis, månadsvis, veckovis och dagvis

    @FXML
    protected void getTransactions() {
        if (transactionList != null) {
            ObservableList<Transaction> transactions =
                    FXCollections.observableArrayList(applicationService.getTransactions());
            transactionList.setItems(transactions);
        }
    }

    // Populate transactions
    private void createNewTransactions() {
        String[] incomeDescription = {"Salary", "Freelance", "Gift", "Bonus", "Stock Dividends", "Swish"};
        String[] expenseDescription = {"Groceries", "Rent", "Transportation", "Utilities", "Entertainment", "Shopping", "Dining"};
        Random random = new Random();

        for (int i = 0; i < 200; i++) {
            boolean isIncome = random.nextBoolean();
            double amount = (isIncome ? 100 + random.nextInt(2000) : 50 + random.nextInt(500));
            String description = isIncome ?
                    incomeDescription[random.nextInt(incomeDescription.length)] :
                    expenseDescription[random.nextInt(expenseDescription.length)];

            LocalDate date = LocalDate.now().minusDays(random.nextInt(365));

            applicationService.addTransaction(new Transaction(isIncome, amount, description, date));
        }
        saveTransactionsToFile();
    }

    public String saveTransactionsToFile() {
        try {
            List<Transaction> transactions = applicationService.getTransactions();
            fileService.saveTransactions(transactions);

            if (fileStatus != null) {
                fileStatus.setText("Transactions saved successfully");
                fileStatus.setStyle("-fx-text-fill: green");
            }

            return "OK: Transactions saved successfully!";
        } catch (Exception exception) {
            if (fileStatus != null) {
                fileStatus.setText("Failed to save: " + exception.getMessage());
                fileStatus.setStyle("-fx-text-fill: red");
            }
            return "ERROR: Transactions failed to save to file: " + exception.getMessage();
        }
    }

    public String loadTransactionsFromFile() {
        try {
            List<Transaction> loadTransactions = fileService.loadTransactions();

            int maxId = loadTransactions.stream()
                    .mapToInt(Transaction::getId)
                    .max().orElse(0);

            Transaction.setID_COUNTER(maxId + 1);

            applicationService.setTransactions(loadTransactions);
            getTransactions();

            return "OK: Transactions loaded successfully!";
        } catch (Exception exception) {
            return "ERROR: Transactions failed to load from file: " + exception.getMessage();
        }
    }

    // -------------------------------------------------------------------------------------------
    // End: Application functions
    // -------------------------------------------------------------------------------------------
}
