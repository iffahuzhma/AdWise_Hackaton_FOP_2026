package my.edu.um.adwise.service;

/**
 * A simple zakat estimate on the investor's wealth in AdWise: cash plus the
 * portfolio's value. Zakat is 2.5% of it once it reaches the nisab (the value
 * of 85 g of gold). The real rules also need the money to be held for one lunar
 * year (haul), so the screen calls this an estimate. Owner: B
 */
public class ZakatService {
    public static final double RATE = 0.025;

    private final double nisab;
    private final String source;

    public ZakatService(double nisab, String source) {
        this.nisab = nisab;
        this.source = source;
    }

    /** Zakat due on this wealth: 2.5% of it at or above the nisab, otherwise 0. */
    public double due(double wealth) {
        if (wealth >= nisab) return wealth * RATE;
        return 0;
    }

    public double getNisab() { return nisab; }
    public String getSource() { return source; }
}
