package dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import comp228labweek11.BankTransaction;

public class TransactionDao {

    public List<BankTransaction> findByAccountId(int accountId) throws SQLException {

        List<BankTransaction> transactions = new ArrayList<>();

        String sql = "SELECT transaction_id, transaction_type, amount, balance_after, transaction_time "
                   + "FROM transactions WHERE account_id = ? "
                   + "ORDER BY transaction_time DESC, transaction_id DESC";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, accountId);

            try (ResultSet r = p.executeQuery()) {

                while (r.next()) {

                    transactions.add(new BankTransaction(
                        r.getLong("transaction_id"),
                        r.getString("transaction_type"),
                        r.getBigDecimal("amount"),
                        r.getBigDecimal("balance_after"),
                        r.getTimestamp("transaction_time")
                    ));
                }
            }
        }
        return transactions;
    }
}