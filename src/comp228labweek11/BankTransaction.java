package comp228labweek11;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class BankTransaction {

    private final long transactionId;
    private final String transactionType;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final Timestamp transactionTime;

    public BankTransaction(long transactionId, String transactionType,
            BigDecimal amount, BigDecimal balanceAfter, Timestamp transactionTime) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transactionTime = transactionTime;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public Timestamp getTransactionTime() {
        return transactionTime;
    }
}