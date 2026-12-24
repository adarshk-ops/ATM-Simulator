package atm.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private final int transactionId;
    private final String transactionType;
    private final BigDecimal amount;
    private final LocalDateTime transactionDate;

    public Transaction(int transactionId,
                       String transactionType,
                       BigDecimal amount,
                       LocalDateTime transactionDate) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.transactionDate = transactionDate;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }
}
