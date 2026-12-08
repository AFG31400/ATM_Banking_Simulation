# ATM Banking Simulator

## Project Description

The ATM Banking Simulator is a Java desktop application designed for a fictional bank called Campus Bank. The application allows users to log in, deposit and withdraw money, check their balance and view their transaction history.

## Technologies Used

- Java (JDK 25.0.1)
- JavaFX SDK 27.0.1
- MySQL 8.0
- MySQL Connector/J [insert version]
- JDBC
- Eclipse IDE
- Java Multithreading

## Application Features

- Account number and PIN authentication
- Balance inquiry
- Deposits and withdrawals
- Transaction history
- Input validation
- Insufficient funds protection
- Concurrent withdrawal protection
- Background database operations
- Logout

## Project Structure

- comp228labweek11: JavaFX interface, account and transaction models, and database connection.
- comp228Servicepackage: Banking operations, input validation and PIN hashing.
- dao: SQL queries, database operations and transaction management.

## Setup Instructions

1. Download or clone this GitHub repository.
2. Import the Java project into Eclipse.
3. Install and configure the JavaFX SDK.
4. Add the JavaFX libraries and MySQL Connector/J JAR to the Java Build Path.
5. Open MySQL Workbench and execute atm_campus_db.sql.
6. Configure DatabaseConnection.java with your local MySQL credentials.
7. Configure the JavaFX VM arguments in Eclipse.
8. Run Main.java.

## JavaFX VM Arguments

--module-path "PATH_TO_JAVAFX_SDK/lib" --add-modules javafx.controls

## Database Configuration

- Database name: atm_campus_db
- Host: localhost
- Port: 3306

## Sample Test Accounts

| Account Number | PIN |
|---|---|
| 1234 | 1111 |
| 5678 | 9999 |

These accounts are fictional and are used for educational testing only.

## Multithreading and User Interface Responsiveness

Multithreading is implemented within the Main class using JavaFX Task and Java Thread. Operations such as login verification, deposits, withdrawals, balance retrieval and transaction history retrieval are executed on background threads.

The purpose of using background threads is to prevent database operations from freezing the graphical user interface. Since JDBC operations may take time to complete, executing them on separate threads allows the JavaFX Application Thread to remain responsive while the database processes requests.

JavaFX Task is used to define the background operations, while Thread is used to execute each task. The setOnSucceeded() and setOnFailed() methods are used to safely update the interface on the JavaFX Application Thread depending on whether an operation succeeds or fails.

The respective action buttons are temporarily disabled while their operations are being processed to prevent duplicate submissions. Status messages are also displayed to inform the user whether an operation is processing, successful or unsuccessful.

## JDBC and Database Connectivity

JDBC establishes communication between the Java application and the MySQL database. The DatabaseConnection class is responsible for establishing the database connection.

The AccountDao and TransactionDao classes are responsible for executing SQL queries and retrieving or modifying database records.

PreparedStatement is used to execute parameterized SQL statements and reduce the risk of SQL injection. Try-with-resources is also used to automatically close database connections, prepared statements and result sets when they are no longer required.

## Database Integrity and Transaction Management

The AccountDao class manages deposits and withdrawals using JDBC and MySQL database transactions.

Auto-commit is disabled so that updating the account balance and inserting the corresponding transaction record are treated as a single unit of work.

If both operations succeed, commit() saves the changes to the database. If an error occurs, rollback() reverses any uncommitted changes, preventing incomplete transactions from affecting the database.

BigDecimal is used to represent monetary values accurately and avoid floating-point precision errors.

## Concurrency and Overdraft Prevention

The application uses SELECT ... FOR UPDATE to lock an account's database row while a deposit or withdrawal is being processed.

This prevents concurrent transactions from reading and modifying the same original balance simultaneously. A second transaction must wait until the first transaction releases its lock before accessing the account row.

Without row locking, two withdrawal requests could read the same available balance and both approve withdrawals, even if their combined amount exceeds the available funds.

By using database transactions and row locking, the application ensures that withdrawals are validated against the updated balance before they are approved.

## Concurrency Test

Two ATM windows were opened using the same account with a starting balance of $1060.00.

A withdrawal of $600.00 was attempted from each window close together. One withdrawal succeeded while the other was rejected due to insufficient funds.

After refreshing both windows, the final balance was $460.00.

This test demonstrates that the application maintains consistent account balances across separate ATM sessions and prevents overdrafts through database transaction management and row locking.

## Author

Naqshband Musafer
301538509
Centennial College
COMP228 - Java Programming
