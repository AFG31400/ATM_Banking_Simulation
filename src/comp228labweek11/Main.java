package comp228labweek11;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.scene.control.TextInputDialog;
import comp228Servicepackage.AtmService;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Button;
import java.math.BigDecimal;
import java.util.List;
import java.sql.Timestamp;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;

public class Main extends Application {
    private final AtmService service = new AtmService();
    private Account loggedInAccount;
    private Stage stage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;

        showLogin();

        stage.setTitle("ATM Campus Bank");
        stage.show();
    }

    private void showLogin() {
        Label message = new Label("Welcome to Campus Bank's ATM");

        TextField accountField = new TextField();
        PasswordField pinField = new PasswordField();
        Button loginButton = new Button("Login");

        VBox vbox = new VBox(20); //the number 20 is 20 pixel spacing that makes each time u invoke vbox to have 20 pixels far apart

        vbox.getChildren().add(message); //longform way to invoke message
        vbox.getChildren().add(new Label("Account Number")); //shortcut to making label faster within the vbox thing itself
        vbox.getChildren().add(accountField); // longform way to invoke textfield
        vbox.getChildren().add(new Label("Pin Number"));
        vbox.getChildren().add(pinField);
        vbox.getChildren().add(loginButton);

        Label statusMessage = new Label(); //meant to display text for when either having not inputted login details or inputted it
        vbox.getChildren().add(statusMessage);

        loginButton.setOnAction(event -> {
            String accountNumber = accountField.getText();
            String pinNumber = pinField.getText();

            if (accountNumber.isEmpty() || pinNumber.isEmpty()) {
                statusMessage.setText("Please enter your account number and PIN!");
                return;
            }
            statusMessage.setText("Checking credentials...");
            loginButton.setDisable(true);

            Task<Account> loginTask = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    return service.login(accountNumber, pinNumber);
                }
            };

            loginTask.setOnSucceeded(e -> {
                loggedInAccount = loginTask.getValue();

                if (loggedInAccount != null) {
                    showDashboard();
                } else {
                    statusMessage.setText("Invalid account number or PIN.");
                }

                loginButton.setDisable(false);
            });

            loginTask.setOnFailed(e -> {
                statusMessage.setText(
                    "Login failed: " + loginTask.getException().getMessage()
                );

                loginButton.setDisable(false);
            });

            Thread thread = new Thread(loginTask);
            thread.setDaemon(true);
            thread.start();
        });

        vbox.setStyle("-fx-background-color: #e8eef5; -fx-padding: 20; -fx-alignment: center;");
        message.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        loginButton.setStyle("-fx-background-color: #2c5282; -fx-text-fill: white;");
        accountField.setMaxWidth(250);
        pinField.setMaxWidth(250);

        Scene scene = new Scene(vbox, 400, 400);

        stage.setScene(scene);
    }

    private void showDashboard() {
        Label welcome = new Label(
            "Welcome, " + loggedInAccount.getcustomerName()
        );

        Label accountNumber = new Label(
            "Account Number: " + loggedInAccount.getaccountNumber()
        );

        Label balance = new Label(
            "Balance: $" + loggedInAccount.getBalance().toPlainString()
        );

        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button refreshButton = new Button("Refresh Balance");
        Button historyButton = new Button("Transaction History");
        Button logoutButton = new Button("Logout");

        Label statusMessage = new Label();

depositButton.setOnAction(e -> {
    TextInputDialog dialog = new TextInputDialog();
    dialog.setTitle("Deposit");
    dialog.setHeaderText("Deposit money into your account");
    dialog.setContentText("Enter amount:");

    dialog.showAndWait().ifPresent(input -> {
        try {
            BigDecimal amount = new BigDecimal(input);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                statusMessage.setText("Enter an amount greater than zero.");
                return;
            }

            depositButton.setDisable(true);
            statusMessage.setText("Processing deposit...");

            Task<Account> depositTask = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    service.deposit(loggedInAccount.getaccountId(), amount);
                    return service.getAccount(loggedInAccount.getaccountId());
                }
            };

            depositTask.setOnSucceeded(event -> {
                loggedInAccount = depositTask.getValue();
                balance.setText(
                    "Balance: $" + loggedInAccount.getBalance().toPlainString()
                );
                statusMessage.setText("Deposit successful!");
                depositButton.setDisable(false);
            });

            depositTask.setOnFailed(event -> {
                statusMessage.setText(
                    "Deposit failed: " + depositTask.getException().getMessage()
                );
                depositButton.setDisable(false);
            });

            Thread thread = new Thread(depositTask);
            thread.setDaemon(true);
            thread.start();
        } catch (NumberFormatException ex) {
            statusMessage.setText("Please enter a valid number.");
        }
    });
});

    withdrawButton.setOnAction(e -> {
    TextInputDialog dialog = new TextInputDialog();
    dialog.setTitle("Withdraw");
    dialog.setHeaderText("Withdraw money from your account");
    dialog.setContentText("Enter amount:");

    dialog.showAndWait().ifPresent(input -> {
        try {
            BigDecimal amount = new BigDecimal(input.trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                statusMessage.setText("Enter an amount greater than zero.");
                return;
            }
            if (amount.scale() > 2) {
                statusMessage.setText("Enter an amount with at most two decimal places.");
                return;
            }

            withdrawButton.setDisable(true);
            statusMessage.setText("Processing withdrawal...");

            Task<Account> withdrawTask = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    service.withdraw(loggedInAccount.getaccountId(), amount);
                    return service.getAccount(loggedInAccount.getaccountId());
                }
            };

            withdrawTask.setOnSucceeded(event -> {
                loggedInAccount = withdrawTask.getValue();
                balance.setText(
                    "Balance: $" + loggedInAccount.getBalance().toPlainString()
                );
                statusMessage.setText("Withdrawal successful!");
                withdrawButton.setDisable(false);
            });

            withdrawTask.setOnFailed(event -> {
                Throwable ex = withdrawTask.getException();
                String msg = (ex != null && ex.getMessage() != null)
                    ? ex.getMessage()
                    : "Withdrawal failed.";
                statusMessage.setText("Withdrawal failed: " + msg);
                withdrawButton.setDisable(false);
            });

            Thread thread = new Thread(withdrawTask);
            thread.setDaemon(true);
            thread.start();
        } catch (NumberFormatException ex) {
            statusMessage.setText("Please enter a valid number.");
        }
    });
});

    refreshButton.setOnAction(e -> {
        refreshButton.setDisable(true);
        statusMessage.setText("Refreshing balance...");

        Task<Account> refreshTask = new Task<>() {
            @Override
            protected Account call() throws Exception {
                return service.getAccount(loggedInAccount.getaccountId());
            }
        };

        refreshTask.setOnSucceeded(event -> {
            loggedInAccount = refreshTask.getValue();

            balance.setText(
                "Balance: $" + loggedInAccount.getBalance().toPlainString()
            );

            statusMessage.setText("Balance updated successfully.");
            refreshButton.setDisable(false);
        });

        refreshTask.setOnFailed(event -> {
            statusMessage.setText("Could not refresh balance.");
            refreshButton.setDisable(false);
        });

        Thread thread = new Thread(refreshTask);
        thread.setDaemon(true);
        thread.start();
    });

        historyButton.setOnAction(e -> {
            int accountId = loggedInAccount.getaccountId();
            historyButton.setDisable(true);
            logoutButton.setDisable(true);
            statusMessage.setText("Loading transaction history...");

            Task<List<BankTransaction>> historyTask = new Task<>() {
                @Override
                protected List<BankTransaction> call() throws Exception {
                    return service.getTransactionHistory(accountId);
                }
            };

            historyTask.setOnSucceeded(event -> {
                showTransactionHistory(historyTask.getValue());
                statusMessage.setText("Transaction history loaded successfully.");
                historyButton.setDisable(false);
                logoutButton.setDisable(false);
            });

            historyTask.setOnFailed(event -> {
                statusMessage.setText("Could not load transaction history.");
                historyButton.setDisable(false);
                logoutButton.setDisable(false);
            });

            Thread thread = new Thread(historyTask);
            thread.setDaemon(true);
            thread.start();
        });

        logoutButton.setOnAction(e -> {
            loggedInAccount = null;
            showLogin();
        });

        VBox dashboard = new VBox(
            15,
            welcome,
            accountNumber,
            balance,
            depositButton,
            withdrawButton,
            refreshButton,
            historyButton,
            logoutButton,
            statusMessage
        );

        dashboard.setStyle("-fx-background-color: #e8eef5; -fx-padding: 20; -fx-alignment: center;");
        welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        balance.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Scene scene = new Scene(dashboard, 500, 450);

        stage.setScene(scene);
    }

    private void showTransactionHistory(List<BankTransaction> transactions) {
        TableView<BankTransaction> table = new TableView<>();

        TableColumn<BankTransaction, Long> idColumn = new TableColumn<>("Transaction ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("transactionId"));

        TableColumn<BankTransaction, Timestamp> timeColumn = new TableColumn<>("Date and Time");
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("transactionTime"));

        TableColumn<BankTransaction, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("transactionType"));

        TableColumn<BankTransaction, BigDecimal> amountColumn = new TableColumn<>("Amount");
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<BankTransaction, BigDecimal> balanceColumn = new TableColumn<>("Balance After");
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));

        table.getColumns().add(idColumn);
        table.getColumns().add(timeColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(amountColumn);
        table.getColumns().add(balanceColumn);

        table.getItems().addAll(transactions);

        VBox layout = new VBox(15);
        layout.getChildren().add(new Label("Transaction History"));
        layout.getChildren().add(table);

        Stage historyStage = new Stage();
        historyStage.initOwner(stage);
        historyStage.initModality(Modality.WINDOW_MODAL);
        historyStage.setTitle("ATM Transaction History");
        historyStage.setScene(new Scene(layout, 750, 450));
        historyStage.show();
    }
}