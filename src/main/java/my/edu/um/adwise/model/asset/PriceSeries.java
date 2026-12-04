package my.edu.um.adwise.model.asset;

/**
 * Monthly prices of one asset, oldest first, stored in a plain array with a counter.
 * Owner: B
 */
public class PriceSeries {
    public static final int MIN_PRICES = 13;   // rule 8: 13 prices give 12 returns

    private final String startMonth;           // e.g. "2023-12"
    private double[] prices = new double[48];
    private int priceCount = 0;

    public PriceSeries(String startMonth) {
        this.startMonth = startMonth;
    }

    /** Appends a price, growing the array by hand when it is full. */
    public void add(double price) {
        if (priceCount == prices.length) {
            double[] bigger = new double[prices.length * 2];
            for (int i = 0; i < priceCount; i++) bigger[i] = prices[i];
            prices = bigger;
        }
        prices[priceCount++] = price;
    }

    public int count() { return priceCount; }
    public double get(int i) { return prices[i]; }
    public String getStartMonth() { return startMonth; }

    public double latest() {
        return priceCount == 0 ? 0 : prices[priceCount - 1];
    }

    /** The month of the latest price, e.g. "2026-11"; startMonth if there is none. */
    public String latestMonth() {
        int year = Integer.parseInt(startMonth.substring(0, 4));
        int month = Integer.parseInt(startMonth.substring(5, 7)) - 1 + Math.max(0, priceCount - 1);  // 0 = Jan
        return (year + month / 12) + "-" + (month % 12 < 9 ? "0" : "") + (month % 12 + 1);
    }

    /** "Nov 2026" for the latest price. */
    public String latestMonthName() {
        String[] names = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };
        String m = latestMonth();
        return names[Integer.parseInt(m.substring(5, 7)) - 1] + " " + m.substring(0, 4);
    }

    /** Monthly simple returns: r_t = (P_t - P_t-1) / P_t-1. Length is count() - 1. */
    public double[] monthlyReturns() {
        if (priceCount < 2) return new double[0];

        double[] returns = new double[priceCount - 1];
        for (int t = 1; t < priceCount; t++) {
            returns[t - 1] = (prices[t] - prices[t - 1]) / prices[t - 1];
        }
        return returns;
    }

    /** One line of prices.txt, without the asset id prefix. */
    public String toFileLine() {
        String line = startMonth;
        for (int i = 0; i < priceCount; i++) line += "|" + prices[i];
        return line;
    }
}
