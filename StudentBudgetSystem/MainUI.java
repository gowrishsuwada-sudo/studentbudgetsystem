import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;

public class MainUI extends Application {

    private ComboBox<String> typeComboBox;
    private ComboBox<String> categoryComboBox;
    private TextField amountField;
    private DatePicker datePicker;
    private Label messageLabel;

    private Label balanceLabel;
    private Label incomeLabel;
    private Label expenseLabel;

    private TableView<Transaction> transactionTable;
    private ObservableList<Transaction> transactionList;

    @Override
    public void start(Stage primaryStage) {
        DatabaseHelper.initializeDatabase();
        primaryStage.setTitle("Student Budget Manager");

        // Header
        Label titleLabel = new Label("Student Budget Manager");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.web("#1D1B20"));

        Label subtitleLabel = new Label("Manage allowances, hostel bills, food, and daily expenses");
        subtitleLabel.setFont(Font.font("Segoe UI", 13));
        subtitleLabel.setTextFill(Color.web("#49454F"));

        // Material 3 Summary Cards
        balanceLabel = new Label("Balance: $0.00");
        balanceLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));

        incomeLabel = new Label("Income: $0.00");
        incomeLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        incomeLabel.setTextFill(Color.web("#0A5B24"));

        expenseLabel = new Label("Expenses: $0.00");
        expenseLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        expenseLabel.setTextFill(Color.web("#8C1D18"));

        HBox balanceCard = createCard(balanceLabel, "#EADDFF");
        HBox incomeCard = createCard(incomeLabel, "#C4EED0");
        HBox expenseCard = createCard(expenseLabel, "#F9DEDC");

        HBox summaryBox = new HBox(12, balanceCard, incomeCard, expenseCard);
        summaryBox.setAlignment(Pos.CENTER_LEFT);

        // Input Controls
        typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Expense", "Income");
        typeComboBox.setValue("Expense");
        styleControl(typeComboBox);

        categoryComboBox = new ComboBox<>();
        categoryComboBox.setEditable(true); // Flexibility: pick from list or type custom category
        loadExpenseCategories();
        styleControl(categoryComboBox);

        typeComboBox.setOnAction(e -> {
            if ("Income".equals(typeComboBox.getValue())) {
                loadIncomeCategories();
            } else {
                loadExpenseCategories();
            }
        });

        amountField = new TextField();
        amountField.setPromptText("Amount ($)");
        amountField.setPrefWidth(120);
        styleControl(amountField);

        datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(130);
        styleControl(datePicker);

        // Material 3 Styled Buttons
        Button addButton = new Button("+ Add Transaction");
        addButton.setStyle(
            "-fx-background-color: #6750A4; -fx-text-fill: white; " +
            "-fx-font-weight: bold; -fx-background-radius: 20px; -fx-padding: 8 16; -fx-cursor: hand;"
        );

        Button deleteButton = new Button("Delete Selected");
        deleteButton.setStyle(
            "-fx-background-color: #FFDAD6; -fx-text-fill: #BA1A1A; " +
            "-fx-font-weight: bold; -fx-background-radius: 20px; -fx-padding: 8 16; -fx-cursor: hand;"
        );

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Segoe UI", 12));

        HBox formBox = new HBox(10, typeComboBox, categoryComboBox, amountField, datePicker, addButton, deleteButton);
        formBox.setAlignment(Pos.CENTER_LEFT);

        VBox formContainer = new VBox(8, formBox, messageLabel);
        formContainer.setPadding(new Insets(14));
        formContainer.setStyle(
            "-fx-background-color: #FFFFFF; -fx-background-radius: 16px; " +
            "-fx-border-color: #E7E0EC; -fx-border-radius: 16px;"
        );

        // TableView
        transactionTable = new TableView<>();
        transactionTable.setPlaceholder(new Label("No transactions recorded yet."));
        transactionTable.setStyle("-fx-background-radius: 12px; -fx-border-radius: 12px;");

        TableColumn<Transaction, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(100);

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(90);

        TableColumn<Transaction, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setPrefWidth(190);

        TableColumn<Transaction, Double> amountCol = new TableColumn<>("Amount ($)");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(100);

        transactionTable.getColumns().addAll(idCol, dateCol, typeCol, catCol, amountCol);
        transactionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Action Handlers
        addButton.setOnAction(e -> handleAddTransaction());
        deleteButton.setOnAction(e -> handleDeleteTransaction());

        // Root Layout (Material 3 surface color)
        VBox root = new VBox(14, titleLabel, subtitleLabel, summaryBox, formContainer, transactionTable);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #FEF7FF;");

        Scene scene = new Scene(root, 760, 580);
        primaryStage.setScene(scene);
        primaryStage.show();

        refreshData();
    }

    private HBox createCard(Label label, String bgColor) {
        HBox card = new HBox(label);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10, 16, 10, 16));
        card.setStyle(String.format(
            "-fx-background-color: %s; -fx-background-radius: 16px; " +
            "-fx-border-radius: 16px;", bgColor
        ));
        return card;
    }

    private void styleControl(Control control) {
        control.setStyle(
            "-fx-background-radius: 8px; -fx-border-radius: 8px; " +
            "-fx-border-color: #79747E; -fx-background-color: #FFFFFF;"
        );
    }

    private void loadExpenseCategories() {
        categoryComboBox.getItems().setAll(
            "Food & Canteen",
            "Hostel Needs",
            "Gaming & Subscriptions",
            "Transport",
            "Academics & Books",
            "Personal Care",
            "Other"
        );
        categoryComboBox.setValue("Food & Canteen");
    }

    private void loadIncomeCategories() {
        categoryComboBox.getItems().setAll(
            "Monthly Allowance",
            "Part-Time Job",
            "Scholarship",
            "Gifts",
            "Other"
        );
        categoryComboBox.setValue("Monthly Allowance");
    }

    private void handleAddTransaction() {
        String type = typeComboBox.getValue();
        String category = categoryComboBox.getValue();
        String amountText = amountField.getText().trim();
        LocalDate selectedDate = datePicker.getValue();

        if (amountText.isEmpty() || category == null || category.trim().isEmpty() || selectedDate == null) {
            showMessage("Please fill in all fields.", true);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                showMessage("Amount must be greater than zero.", true);
                return;
            }
        } catch (NumberFormatException ex) {
            showMessage("Invalid amount. Enter numbers only (e.g. 25.50).", true);
            return;
        }

        Transaction transaction = new Transaction(type, category.trim(), amount, selectedDate.toString());
        if (DatabaseHelper.insertTransaction(transaction)) {
            showMessage("Transaction added successfully.", false);
            amountField.clear();
            refreshData();
        } else {
            showMessage("Failed to save to database.", true);
        }
    }

    private void handleDeleteTransaction() {
        Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a transaction from the table to delete.", true);
            return;
        }

        if (DatabaseHelper.deleteTransaction(selected.getId())) {
            showMessage("Transaction deleted successfully.", false);
            refreshData();
        } else {
            showMessage("Failed to delete transaction.", true);
        }
    }

    private void refreshData() {
        ArrayList<Transaction> transactions = DatabaseHelper.getAllTransactions();
        transactionList = FXCollections.observableArrayList(transactions);
        transactionTable.setItems(transactionList);

        double totalIncome = 0.0;
        double totalExpense = 0.0;

        for (Transaction t : transactions) {
            if ("Income".equalsIgnoreCase(t.getType())) {
                totalIncome += t.getAmount();
            } else if ("Expense".equalsIgnoreCase(t.getType())) {
                totalExpense += t.getAmount();
            }
        }

        double balance = totalIncome - totalExpense;
        incomeLabel.setText(String.format("Income: $%.2f", totalIncome));
        expenseLabel.setText(String.format("Expenses: $%.2f", totalExpense));
        balanceLabel.setText(String.format("Balance: $%.2f", balance));

        if (balance < 0) {
            balanceLabel.setTextFill(Color.web("#BA1A1A"));
        } else {
            balanceLabel.setTextFill(Color.web("#21005D"));
        }
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.setTextFill(isError ? Color.web("#BA1A1A") : Color.web("#0A5B24"));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
