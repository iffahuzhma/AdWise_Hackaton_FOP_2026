package my.edu.um.adwise.model.portfolio;

import my.edu.um.adwise.io.FileFormat;

/**
 * An investor's portfolio: a plain Holding[] array with a counter.
 * Owner: B
 */
public class Portfolio {
    public static final int MAX_HOLDINGS = 20;

    private final String ownerId;
    private double invested;
    private String date;                 // yyyy-mm-dd of the last invest or rebalance
    private final Holding[] holdings = new Holding[MAX_HOLDINGS];
    private int holdingCount = 0;

    public Portfolio(String ownerId, double invested, String date) {
        this.ownerId = ownerId;
        this.invested = invested;
        this.date = date;
    }

    public void addHolding(Holding h) {
        holdings[holdingCount++] = h;
    }

    public int count() { return holdingCount; }
    public Holding get(int i) { return holdings[i]; }

    public double totalValue() {
        double total = 0;
        for (int i = 0; i < holdingCount; i++) total += holdings[i].currentValue();
        return total;
    }

    /** Weight of holding i at today's prices. */
    public double currentWeight(int i) {
        double total = totalValue();
        return total == 0 ? 0 : holdings[i].currentValue() / total;
    }

    /** Share of the current value held in stocks and REITs (rule 7). */
    public double equityShare() {
        double share = 0;
        for (int i = 0; i < holdingCount; i++)
            if (holdings[i].getAsset().isEquity()) share += currentWeight(i);
        return share;
    }

    public String toFileLine() {
        String line = ownerId + "|" + FileFormat.money(invested) + "|" + date;
        for (int i = 0; i < holdingCount; i++) line += "|" + holdings[i].toFileField();
        return line;
    }

    public String getOwnerId() { return ownerId; }
    public double getInvested() { return invested; }
    public void setInvested(double invested) { this.invested = invested; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
