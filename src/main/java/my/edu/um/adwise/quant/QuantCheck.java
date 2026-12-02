package my.edu.um.adwise.quant;

import my.edu.um.adwise.exception.RiskLimitExceededException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.BondFund;
import my.edu.um.adwise.model.asset.MoneyMarketFund;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.model.asset.Stock;
import my.edu.um.adwise.model.profile.Moderate;
import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Stand-alone check of the quant engine against figures worked out by hand.
 *
 * The same 13 prices are in docs/quantcheck-prices.csv. In a spreadsheet:
 *   monthly return  = (P_t - P_t-1) / P_t-1
 *   yearly return   = AVERAGE(returns) * 12
 *   covariance      = COVARIANCE.S(returns A, returns B) * 12
 *   volatility      = SQRT(w^T . cov . w)
 * The EXPECTED_ values below came from doing exactly that. Screenshot the
 * spreadsheet next to this program's output for the report.
 *
 * Run it from the project folder:
 *   ./mvnw -q compile
 *   java -cp target/classes my.edu.um.adwise.quant.QuantCheck
 * or run main from the IDE.
 * Owner: D
 */
public class QuantCheck {

    // ---------------- the hand-picked prices ----------------

    static final double[] STOCK = { 10.00, 10.50, 10.20, 10.80, 11.00, 10.60, 11.20,
                                    11.50, 11.10, 11.80, 12.00, 11.70, 12.30 };
    static final double[] BOND  = { 5.00, 5.02, 5.03, 5.01, 5.05, 5.06, 5.08,
                                    5.07, 5.10, 5.12, 5.11, 5.14, 5.15 };
    static final double[] MMF   = { 1.000, 1.003, 1.006, 1.009, 1.012, 1.015, 1.018,
                                    1.021, 1.024, 1.027, 1.030, 1.033, 1.036 };

    // ---------------- the spreadsheet's answers ----------------

    static final double[] EXPECTED_MEANS = { 0.2173081291, 0.0296661541, 0.0354193186 };
    static final double EXPECTED_COV_STOCK_STOCK = 0.0187166318;
    static final double EXPECTED_COV_STOCK_BOND  = -0.0004579585;
    static final double[] MIX = { 0.40, 0.30, 0.30 };
    static final double EXPECTED_MIX_RETURN = 0.1064488934;
    static final double EXPECTED_MIX_VOL    = 0.0538400435;

    static final double TOLERANCE = 1e-6;

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Asset[] assets = {
            asset(new Stock("QSTK", "Check Stock", "Test", true, true), STOCK),
            asset(new BondFund("QBND", "Check Sukuk Fund", "Test", true, true), BOND),
            asset(new MoneyMarketFund("QMMF", "Check Money Market", "Test", true, true), MMF)
        };
        int n = assets.length;

        System.out.println("=== AdWise QuantCheck ===\n");

        // 1. yearly mean returns
        System.out.println("1. Yearly mean return (AVERAGE x 12)");
        double[] mu = Stats.annualMeans(assets, n);
        for (int i = 0; i < n; i++)
            check(assets[i].getId(), mu[i], EXPECTED_MEANS[i]);

        // 2. covariance
        System.out.println("\n2. Yearly covariance (COVARIANCE.S x 12)");
        double[][] cov = Stats.annualCovariance(assets, n);
        check("cov(QSTK, QSTK)", cov[0][0], EXPECTED_COV_STOCK_STOCK);
        check("cov(QSTK, QBND)", cov[0][1], EXPECTED_COV_STOCK_BOND);
        check("matrix is symmetric", cov[1][0], cov[0][1]);
        System.out.printf("   (single-asset volatility: QSTK %.2f%%, QBND %.2f%%, QMMF %.2f%%)%n",
                100 * Math.sqrt(cov[0][0]), 100 * Math.sqrt(cov[1][1]), 100 * Math.sqrt(cov[2][2]));

        // 3. a fixed mix
        System.out.println("\n3. Mix 40% / 30% / 30%");
        check("return  w . mu", Stats.portfolioReturn(MIX, mu, n), EXPECTED_MIX_RETURN);
        check("volatility  sqrt(w'Cw)", Stats.portfolioVolatility(MIX, cov, n), EXPECTED_MIX_VOL);

        // 4. optimiser, Moderate profile
        System.out.println("\n4. Optimiser, Moderate profile (20,000 draws, seed 42)");
        RiskProfile profile = new Moderate();
        Optimizer opt = new Optimizer(20000, 0.03, 42);
        OptimizerResult a, b;
        try {
            a = opt.optimize(assets, n, profile);
            b = opt.optimize(assets, n, profile);
        } catch (RiskLimitExceededException e) {
            System.out.println("   FAIL  optimiser found no portfolio: " + e.getMessage());
            failed++;
            summary();
            return;
        }
        for (int i = 0; i < n; i++)
            System.out.printf("   %-5s %6.2f%%%n", assets[i].getId(), 100 * a.weights[i]);
        System.out.printf("   return %.2f%%, volatility %.2f%%, Sharpe %.2f (%d of 20,000 draws obeyed the rules)%n",
                100 * a.expectedReturn, 100 * a.volatility, a.sharpe, a.sampleCount);

        double sum = 0, max = 0, equity = 0;
        for (int i = 0; i < n; i++) {
            sum += a.weights[i];
            if (a.weights[i] > max) max = a.weights[i];
            if (assets[i].isEquity()) equity += a.weights[i];
        }
        check("weights add up to 100%", sum, 1.0);
        rule("no weight above 40% (rule 4)", max <= Optimizer.MAX_WEIGHT);
        rule("no negative weight (rule 5)", min(a.weights, n) >= 0);
        rule("equity within " + pct(profile.maxEquityShare()) + " (rule 7)",
                equity <= profile.maxEquityShare());
        rule("volatility within " + pct(profile.maxVolatility()) + " (rule 7)",
                a.volatility <= profile.maxVolatility());
        check("reported return matches w . mu", a.expectedReturn, Stats.portfolioReturn(a.weights, mu, n));
        check("reported volatility matches sqrt(w'Cw)", a.volatility,
                Stats.portfolioVolatility(a.weights, cov, n));
        check("Sharpe = (return - 3%) / volatility", a.sharpe, (a.expectedReturn - 0.03) / a.volatility);

        // 5. same seed, same answer
        System.out.println("\n5. Run again with the same seed");
        boolean same = true;
        for (int i = 0; i < n; i++) if (a.weights[i] != b.weights[i]) same = false;
        rule("identical weights", same);

        summary();
    }

    // ---------------- helpers ----------------

    private static Asset asset(Asset a, double[] prices) {
        PriceSeries s = new PriceSeries("2025-01");
        for (int i = 0; i < prices.length; i++) s.add(prices[i]);
        a.setPrices(s);
        return a;
    }

    private static void check(String what, double actual, double expected) {
        boolean ok = Math.abs(actual - expected) <= TOLERANCE;
        System.out.printf("   %s  %-40s program %.10f   expected %.10f%n",
                ok ? "PASS" : "FAIL", what, actual, expected);
        if (ok) passed++; else failed++;
    }

    private static void rule(String what, boolean ok) {
        System.out.printf("   %s  %s%n", ok ? "PASS" : "FAIL", what);
        if (ok) passed++; else failed++;
    }

    private static double min(double[] x, int n) {
        double m = x[0];
        for (int i = 1; i < n; i++) if (x[i] < m) m = x[i];
        return m;
    }

    private static String pct(double x) {
        return Math.round(x * 100) + "%";
    }

    private static void summary() {
        System.out.println("\n" + passed + " passed, " + failed + " failed"
                + (failed == 0 ? ": the quant engine matches the hand-worked figures." : "."));
    }
}
