package my.edu.um.adwise.quant;

import my.edu.um.adwise.exception.RiskLimitExceededException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Monte Carlo search for the highest-Sharpe portfolio that obeys every rule.
 * Stands in for Markowitz optimisation, which needs a matrix inverse.
 * Owner: B
 */
public class Optimizer {
    public static final double MAX_WEIGHT = 0.40;

    private final int simulations;
    private final double riskFree;
    private final long seed;

    public Optimizer(int simulations, double riskFree, long seed) {
        this.simulations = simulations;
        this.riskFree = riskFree;
        this.seed = seed;
    }

    public OptimizerResult optimize(Asset[] assets, int n, RiskProfile profile)
            throws RiskLimitExceededException {
        Rng rng = new Rng(seed);                     // same inputs -> same answer
        double[] mu = Stats.annualMeans(assets, n);
        double[][] cov = Stats.annualCovariance(assets, n);

        // TODO(B):
        // for s in 0..simulations-1:
        //   1. w[i] = -Math.log(rng.nextDouble()), then divide each by the sum
        //      (this samples evenly over all weight mixes)
        //   2. skip if any w[i] > MAX_WEIGHT
        //   3. skip if the equity share (sum of w[i] where assets[i].isEquity())
        //      > profile.maxEquityShare()
        //   4. vol = Stats.portfolioVolatility(w, cov, n); skip if > profile.maxVolatility()
        //   5. ret = Stats.portfolioReturn(w, mu, n); sharpe = (ret - riskFree) / vol
        //   6. record (vol, ret) for the frontier chart; keep a copy of w if sharpe is the best so far
        // If nothing survived, throw:
        throw new RiskLimitExceededException(
                "No mix of these assets fits a " + profile.name().toLowerCase()
                + " risk limit. Add a lower-risk asset such as a sukuk or money market fund.");
    }
}
