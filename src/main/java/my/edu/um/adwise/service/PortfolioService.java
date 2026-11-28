package my.edu.um.adwise.service;

import my.edu.um.adwise.exception.AllocationLimitException;
import my.edu.um.adwise.exception.InsufficientDataException;
import my.edu.um.adwise.exception.InvalidAmountException;
import my.edu.um.adwise.exception.NonCompliantAssetException;
import my.edu.um.adwise.exception.RiskLimitExceededException;
import my.edu.um.adwise.exception.RiskProfileNotSetException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.quant.Optimizer;
import my.edu.um.adwise.quant.OptimizerResult;

/** Builds, checks and funds portfolios (rules 2-8). Owner: B */
public class PortfolioService {
    public static final double MIN_INVESTMENT = 100.00;
    public static final int MIN_HOLDINGS = 3;
    public static final double WEIGHT_TOLERANCE = 0.0001;   // 0.01%

    private final Optimizer optimizer;

    public PortfolioService(Optimizer optimizer) {
        this.optimizer = optimizer;
    }

    /** Rules 2, 4 (count), 6 and 8: checks the investor and the chosen assets. */
    public void checkCandidates(Investor inv, Asset[] chosen, int n)
            throws RiskProfileNotSetException, NonCompliantAssetException,
                   InsufficientDataException, AllocationLimitException {
        // TODO(B):
        // - inv.getProfile() == null           -> RiskProfileNotSetException
        // - n < MIN_HOLDINGS                    -> AllocationLimitException
        // - shariahOnly and !isShariahCompliant -> NonCompliantAssetException (name the asset)
        // - !isActive or prices < 13            -> InsufficientDataException (name the asset)
    }

    /** Rule 3: at least RM100 and no more than the cash balance. */
    public double parseAmount(Investor inv, String text) throws InvalidAmountException {
        // TODO(B): Double.parseDouble inside try/catch NumberFormatException.
        throw new InvalidAmountException("TODO(B): parseAmount");
    }

    /** Runs the optimiser on checked candidates. */
    public OptimizerResult propose(Investor inv, Asset[] chosen, int n)
            throws RiskProfileNotSetException, NonCompliantAssetException,
                   InsufficientDataException, AllocationLimitException, RiskLimitExceededException {
        checkCandidates(inv, chosen, n);
        return optimizer.optimize(chosen, n, inv.getProfile());
    }

    /** Rules 4, 5 and 7 for weights the investor typed or adjusted. */
    public void checkWeights(Investor inv, Asset[] chosen, double[] weights, int n)
            throws AllocationLimitException, RiskLimitExceededException {
        // TODO(B):
        // - any weight < 0 or > Optimizer.MAX_WEIGHT -> AllocationLimitException
        // - |sum - 1| > WEIGHT_TOLERANCE               -> AllocationLimitException
        // - volatility or equity share over the profile -> RiskLimitExceededException
    }

    /** Checks everything, buys units at the latest prices and takes the cash. */
    public Portfolio invest(Investor inv, Asset[] chosen, double[] weights, int n,
                            double amount, String today)
            throws RiskProfileNotSetException, NonCompliantAssetException, InsufficientDataException,
                   AllocationLimitException, RiskLimitExceededException {
        checkCandidates(inv, chosen, n);
        checkWeights(inv, chosen, weights, n);
        Portfolio p = new Portfolio(inv.getId(), amount, today);
        // TODO(B): units = amount * weights[i] / latest price; p.addHolding(new Holding(...));
        //          inv.setCash(inv.getCash() - amount);
        return p;
    }
}
