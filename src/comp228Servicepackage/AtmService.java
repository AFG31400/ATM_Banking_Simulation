package comp228Servicepackage;
import java.math.BigDecimal;
import java.sql.SQLException;
import comp228labweek11.Account;
import dao.AccountDao;
import java.util.List;
import dao.TransactionDao;
import comp228labweek11.BankTransaction;

public class AtmService {

    private final AccountDao accounts = new AccountDao();
    private final TransactionDao transactions = new TransactionDao();
    public Account login(String number, String pin) throws SQLException {
        return accounts.findByCredentials(number, pin);
    }
    public Account getAccount(int id) throws SQLException {
        return accounts.findById(id);
    }
    public void deposit(int accountId, BigDecimal amount) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than two decimal places.");
        }
        accounts.deposit(accountId, amount);
    }
    public void withdraw(int accountId, BigDecimal amount) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than two decimal places.");
        }
        accounts.withdraw(accountId, amount);
    }
    public List<BankTransaction> getTransactionHistory(int accountId) throws SQLException {
        return transactions.findByAccountId(accountId);
    }
}