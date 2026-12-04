package my.edu.um.adwise.store;

import my.edu.um.adwise.io.FileFormat;
import my.edu.um.adwise.model.portfolio.Transaction;

/** Every transaction, oldest first, in a plain array with a counter. Owner: B */
public class TransactionStore {
    private Transaction[] transactions = new Transaction[32];
    private int transactionCount = 0;

    public void add(Transaction t) {
        if (transactionCount == transactions.length) {
            Transaction[] bigger = new Transaction[transactions.length * 2];
            for (int i = 0; i < transactionCount; i++) bigger[i] = transactions[i];
            transactions = bigger;
        }
        transactions[transactionCount++] = t;
    }

    public String nextId() {
        return FileFormat.id("t", transactionCount + 1, 4);
    }

    /** All transactions of one user, newest first. */
    public Transaction[] forUser(String userId) {
        int matches = 0;
        for (int i = 0; i < transactionCount; i++)
            if (transactions[i].getUserId().equals(userId)) matches++;

        Transaction[] out = new Transaction[matches];
        int k = 0;
        for (int i = transactionCount - 1; i >= 0; i--)      // newest first
            if (transactions[i].getUserId().equals(userId)) out[k++] = transactions[i];
        return out;
    }

    public int count() { return transactionCount; }
    public Transaction get(int i) { return transactions[i]; }
}
