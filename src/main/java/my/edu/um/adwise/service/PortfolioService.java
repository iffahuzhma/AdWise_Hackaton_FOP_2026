package my.edu.um.adwise.service;

import my.edu.um.adwise.io.FileFormat;
import my.edu.um.adwise.exception.AllocationLimitException;
import my.edu.um.adwise.exception.InsufficientDataException;
import my.edu.um.adwise.exception.InvalidAmountException;
import my.edu.um.adwise.exception.NonCompliantAssetException;
import my.edu.um.adwise.exception.RiskLimitExceededException;
import my.edu.um.adwise.exception.RiskProfileNotSetException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.model.portfolio.Holding;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.quant.Optimizer;
import my.edu.um.adwise.quant.OptimizerResult;
import my.edu.um.adwise.quant.Stats;

/**
 * Builds, checks and funds portfolios. Each business rule is one check that
 * throws its own custom exception (rules 2-8).
 * Owner: B
 */
public class PortfolioService {
    public static final double MIN_INVESTMENT = 100.00;
    public static final int MIN_HOLDINGS = 3;
    /** Weights may be off by up to 0.5% in total (screens show them rounded to 0.1%). */
    public static final double WEIGHT_TOLERANCE = 0.005;

    private final Optimizer optimizer;

    public PortfolioService(Optimizer optimizer) {
        this.optimizer = optimizer;
    }

    // ---------------- rules 2, 4, 6, 8: who is investing, and in what ----------------

    public void checkCandidates(Investor inv, Asset[] chosen, int n)
            throws RiskProfileNotSetException, NonCompliantAssetException,
                   InsufficientDataException, AllocationLimitException {
        if (inv.getProfile() == null)                                        // rule 2
            throw new RiskProfileNotSetException(
                    "Take the risk quiz before building a portfolio.");
        if (n < MIN_HOLDINGS)                                                // rule 4
            throw new AllocationLimitException("Pick at least " + MIN_HOLDINGS
                    + " assets: no single asset may be more than 40% of a portfolio.");
        if (n > Portfolio.MAX_HOLDINGS)
            throw new AllocationLimitException("Pick at most " + Portfolio.MAX_HOLDINGS + " assets.");

        for (int i = 0; i < n; i++) {
            Asset a = chosen[i];
            for (int j = 0; j < i; j++)
                if (chosen[j].getId().equals(a.getId()))
                    throw new AllocationLimitException(a.getName() + " is picked twice.");
            if (inv.isShariahOnly() && !a.isShariahCompliant())              // rule 6
                throw new NonCompliantAssetException(a.getName() + " is not Shariah-compliant. "
                        + "Remove it, or turn off Shariah-only mode.");
            if (!a.isActive())                                               // rule 8
                throw new InsufficientDataException(a.getName() + " is no longer available.");
            int prices = a.getPrices().count();
            if (prices < PriceSeries.MIN_PRICES || a.getPrices().latest() <= 0)
                throw new InsufficientDataException(a.getName() + " has only " + prices
                        + " monthly prices; at least " + PriceSeries.MIN_PRICES + " are needed.");
        }
    }

    // ---------------- rule 3: the amount ----------------

    /** Cash the investor can use: their cash plus what their current portfolio is worth. */
    public double available(Investor inv, Portfolio existing) {
        return inv.getCash() + (existing == null ? 0 : existing.totalValue());
    }

    /** Reads the amount typed on screen and checks rule 3. */
    public double parseAmount(Investor inv, Portfolio existing, String text)
            throws InvalidAmountException {
        double amount;
        try {
            amount = Double.parseDouble(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Enter the amount as a number, for example 500.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount))      // "NaN" and "Infinity" parse
            throw new InvalidAmountException("Enter the amount as a number, for example 500.");
        checkAmount(inv, existing, amount);
        return amount;
    }

    public void checkAmount(Investor inv, Portfolio existing, double amount)
            throws InvalidAmountException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < MIN_INVESTMENT)
            throw new InvalidAmountException("The minimum investment is RM"
                    + money(MIN_INVESTMENT) + ".");
        double max = available(inv, existing);
        if (amount > max + 0.005)
            throw new InvalidAmountException("You only have RM" + money(max) + " available.");
    }

    // ---------------- optimiser ----------------

    public OptimizerResult propose(Investor inv, Asset[] chosen, int n)
            throws RiskProfileNotSetException, NonCompliantAssetException,
                   InsufficientDataException, AllocationLimitException, RiskLimitExceededException {
        checkCandidates(inv, chosen, n);
        return optimizer.optimize(chosen, n, inv.getProfile());
    }

    // ---------------- rules 4, 5, 7: weights the investor typed or adjusted ----------------

    public void checkWeights(Investor inv, Asset[] chosen, double[] weights, int n)
            throws AllocationLimitException, RiskLimitExceededException {
        if (weights == null || weights.length < n)
            throw new AllocationLimitException("Give a weight for every asset.");

        double sum = 0;
        double equity = 0;
        for (int i = 0; i < n; i++) {
            double w = weights[i];
            if (Double.isNaN(w) || w < 0)                                    // rule 5
                throw new AllocationLimitException(
                        "Weights cannot be negative (no short-selling).");
            if (w > Optimizer.MAX_WEIGHT + 0.0005)                           // rule 4
                throw new AllocationLimitException(chosen[i].getName() + " is " + pct(w)
                        + ": no single asset may be more than 40%.");
            sum += w;
            if (chosen[i].isEquity()) equity += w;
        }
        if (Math.abs(sum - 1) > WEIGHT_TOLERANCE)                            // rule 5
            throw new AllocationLimitException("Your weights add up to " + pct(sum)
                    + "; they must add up to 100%.");

        RiskProfile profile = inv.getProfile();                              // rule 7
        if (equity / sum > profile.maxEquityShare() + 0.0005)
            throw new RiskLimitExceededException("Stocks and REITs make up " + pct(equity / sum)
                    + " of this mix; a " + profile.name().toLowerCase()
                    + " profile allows at most " + pct(profile.maxEquityShare()) + ".");
        double[] w = normalise(weights, n);
        double vol = Stats.portfolioVolatility(w, Stats.annualCovariance(chosen, n), n);
        if (vol > profile.maxVolatility())
            throw new RiskLimitExceededException("This mix swings about " + pct(vol)
                    + " a year; a " + profile.name().toLowerCase()
                    + " profile allows at most " + pct(profile.maxVolatility()) + ".");
    }

    // ---------------- invest ----------------

    /**
     * Checks every rule, sells any existing portfolio back into cash, then buys
     * units of each asset at its latest price.
     */
    public Portfolio invest(Investor inv, Portfolio existing, Asset[] chosen, double[] weights,
                            int n, double amount, String today)
            throws RiskProfileNotSetException, NonCompliantAssetException,
                   InsufficientDataException, AllocationLimitException,
                   RiskLimitExceededException, InvalidAmountException {
        checkCandidates(inv, chosen, n);
        checkAmount(inv, existing, amount);
        checkWeights(inv, chosen, weights, n);

        double[] w = normalise(weights, n);       // exactly 100% after rounding on screen
        Portfolio p = new Portfolio(inv.getId(), amount, today);
        for (int i = 0; i < n; i++) {
            double units = amount * w[i] / chosen[i].currentPrice();   // bought at today's price
            p.addHolding(new Holding(chosen[i], w[i], units));
        }
        inv.setCash(available(inv, existing) - amount);   // old portfolio sold first
        return p;
    }

    // ---------------- history ----------------

    /**
     * What today's holdings would have been worth at each month's prices, oldest
     * first. It covers the months that every holding has a price for, counted
     * back from the latest month: value[k] = sum of units x price in month k.
     */
    public double[] history(Portfolio p) {
        int n = p.count();
        if (n == 0) return new double[0];
        int months = p.get(0).getAsset().getPrices().count();
        for (int i = 1; i < n; i++)
            months = Math.min(months, p.get(i).getAsset().getPrices().count());

        double[] value = new double[months];
        for (int k = 0; k < months; k++) {
            for (int i = 0; i < n; i++) {
                Holding h = p.get(i);
                PriceSeries prices = h.getAsset().getPrices();
                int index = prices.count() - months + k;     // line the series up at the end
                value[k] += h.getUnits() * prices.get(index);
            }
        }
        return value;
    }

    // ---------------- helpers ----------------

    /** A copy of the first n weights, scaled so they add up to exactly 1. */
    private static double[] normalise(double[] weights, int n) {
        double sum = 0;
        for (int i = 0; i < n; i++) sum += weights[i];
        double[] w = new double[n];
        for (int i = 0; i < n; i++) w[i] = weights[i] / sum;
        return w;
    }

    private static String pct(double x) {
        return (Math.round(x * 1000) / 10.0) + "%";
    }

    private static String money(double x) {
        return FileFormat.money(x);
    }
}
