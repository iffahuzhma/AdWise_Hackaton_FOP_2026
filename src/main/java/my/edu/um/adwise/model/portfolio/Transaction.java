package my.edu.um.adwise.model.portfolio;

import my.edu.um.adwise.io.FileFormat;

/** One line of transactions.txt (rule 10). Owner: B */
public class Transaction {
    private final String id;
    private final String userId;
    private final String date;
    private final String type;      // INVEST or REBALANCE
    private final double amount;
    private final String detail;

    public Transaction(String id, String userId, String date, String type, double amount, String detail) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.type = type;
        this.amount = amount;
        this.detail = detail;
    }

    public String toFileLine() {
        return id + "|" + userId + "|" + date + "|" + type + "|"
                + FileFormat.money(amount) + "|" + detail;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getDate() { return date; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getDetail() { return detail; }
}
