package dao;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import comp228labweek11.Account;
import comp228Servicepackage.PinHasher;

public class AccountDao {

    public Account findByCredentials(String number, String pin) throws SQLException {
        String sql = "SELECT account_id, account_number, customer_name, balance "
                   + "FROM accounts WHERE account_number = ? AND pin_hash = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, number);
            p.setString(2, PinHasher.sha256(pin));

            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return new Account(
                        r.getInt("account_id"),
                        r.getString("account_number"),
                        r.getString("customer_name"),
                        r.getBigDecimal("balance")
                    );
                }
            }
        }

        return null;
    }

    public Account findById(int id) throws SQLException {
        String sql = "SELECT account_id, account_number, customer_name, balance "
                   + "FROM accounts WHERE account_id = ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, id);

            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return new Account(
                        r.getInt("account_id"),
                        r.getString("account_number"),
                        r.getString("customer_name"),
                        r.getBigDecimal("balance")
                    );
                }
            }
        }

        return null;
    }

    public void deposit(int accountId, BigDecimal amount) throws SQLException {
        String lockSql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        String insertTxSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) "
                           + "VALUES (?, 'DEPOSIT', ?, ?)";

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);

            try {
                BigDecimal currentBalance;

                try (PreparedStatement lockStmt = c.prepareStatement(lockSql)) {
                    lockStmt.setInt(1, accountId);
                    try (ResultSet rs = lockStmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Account not found: " + accountId);
                        }
                        currentBalance = rs.getBigDecimal("balance");
                    }
                }

                BigDecimal newBalance = currentBalance.add(amount);

                try (PreparedStatement updateStmt = c.prepareStatement(updateSql)) {
                    updateStmt.setBigDecimal(1, newBalance);
                    updateStmt.setInt(2, accountId);
                    updateStmt.executeUpdate();
                }

                try (PreparedStatement txStmt = c.prepareStatement(insertTxSql)) {
                    txStmt.setInt(1, accountId);
                    txStmt.setBigDecimal(2, amount);
                    txStmt.setBigDecimal(3, newBalance);
                    txStmt.executeUpdate();
                }

                c.commit();
            } catch (Exception ex) {
                try {
                    c.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                if (ex instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                throw new SQLException("Deposit failed", ex);
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public void withdraw(int accountId, BigDecimal amount) throws SQLException {
        String lockSql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        String insertTxSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) "
                           + "VALUES (?, 'WITHDRAWAL', ?, ?)";

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);

            try {
                BigDecimal currentBalance;

                try (PreparedStatement lockStmt = c.prepareStatement(lockSql)) {
                    lockStmt.setInt(1, accountId);
                    try (ResultSet rs = lockStmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Account not found: " + accountId);
                        }
                        currentBalance = rs.getBigDecimal("balance");
                    }
                }

                if (currentBalance.compareTo(amount) < 0) {
                    throw new SQLException("Insufficient funds.");
                }

                BigDecimal newBalance = currentBalance.subtract(amount);

                try (PreparedStatement updateStmt = c.prepareStatement(updateSql)) {
                    updateStmt.setBigDecimal(1, newBalance);
                    updateStmt.setInt(2, accountId);
                    updateStmt.executeUpdate();
                }

                try (PreparedStatement txStmt = c.prepareStatement(insertTxSql)) {
                    txStmt.setInt(1, accountId);
                    txStmt.setBigDecimal(2, amount);
                    txStmt.setBigDecimal(3, newBalance);
                    txStmt.executeUpdate();
                }

                c.commit();
            } catch (Exception ex) {
                try {
                    c.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                if (ex instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                throw new SQLException("Withdrawal failed", ex);
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}