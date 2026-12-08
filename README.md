# ATM Banking Simulator

## Project Description

The ATM Banking Simulator is a Java desktop application designed for a fictional bank called Campus Bank. The application allows users to log in, deposit and withdraw money, check their balance and view their transaction history.

## Technologies Used

- Java (JDK [insert version])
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

These accounts are fictional and are used for educational testing only.

## Multithreading and Database Integrity

JavaFX Task and Thread are used to execute database operations in the background and keep the application responsive.

JDBC transactions, row locking, commit and rollback are used to maintain database consistency and prevent concurrent withdrawals from causing an overdraft.

## Concurrency Test

Two ATM windows were opened using the same account with a starting balance of $1060.00.

A withdrawal of $600.00 was attempted from each window. One withdrawal succeeded while the other was rejected due to insufficient funds.

After refreshing both windows, the final balance was $460.00.

## Author
Naqshband Musafer - 301538509

Naqshband Musafer
Centennial College
COMP228 - Java Programming
