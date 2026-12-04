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

        double[] best = null;
        double bestSharpe = Double.NEGATIVE_INFINITY, bestRet = 0, bestVol = 0;
        double bestScore = Double.NEGATIVE_INFINITY;
        double[] sampleVols = new double[simulations];
        double[] sampleReturns = new double[simulations];
        int sampleCount = 0;
        double[] w = new double[n];

        for (int s = 0; s < simulations; s++) {
            // 1. random weights that add up to 1
            //    -log(random) gives mostly small numbers and a few big ones, so some
            //    draws lean heavily on 2 or 3 assets. Plain random numbers all land
            //    near the average, so almost no draw is mostly sukuk or mostly shares.
            //    (Tested on 12 assets: 393 Moderate draws passed the rules this way,
            //    only 12 with plain random numbers.)
            double total = 0;
            for (int i = 0; i < n; i++) {
                w[i] = -Math.log(rng.nextDouble());
                total += w[i];
            }
            boolean ok = true;
            double equity = 0;
            for (int i = 0; i < n; i++) {
                w[i] = w[i] / total;
                if (w[i] > MAX_WEIGHT) ok = false;              // 2. rule 4: max 40%
                if (assets[i].isEquity()) equity += w[i];
            }
            if (!ok || equity > profile.maxEquityShare()) continue;   // 3. rule 7: equity

            double vol = Stats.portfolioVolatility(w, cov, n);
            if (vol > profile.maxVolatility()) continue;        // 4. rule 7: volatility

            double ret = Stats.portfolioReturn(w, mu, n);
            double sharpe = (ret - riskFree) / vol;             // 5. Sharpe ratio
            double score = ret - 0.5 * profile.riskAversion() * vol * vol;   // risk appetite

            sampleVols[sampleCount] = vol;                      // 6. keep for the frontier chart
            sampleReturns[sampleCount] = ret;
            sampleCount++;

            if (score > bestScore) {                            // best so far: copy it
                bestScore = score;
                bestSharpe = sharpe;
                bestRet = ret;
                bestVol = vol;
                best = new double[n];
                for (int i = 0; i < n; i++) best[i] = w[i];
            }
        }

        if (best == null) {
            String name = profile.name().toLowerCase();
            String article = name.startsWith("a") ? "an " : "a ";     // "an aggressive", "a moderate"
            throw new RiskLimitExceededException(
                    "No mix of these assets fits " + article + name
                    + " risk limit. Add a lower-risk asset such as a sukuk or money market fund.");
        }
        return new OptimizerResult(best, bestRet, bestVol, bestSharpe,
                                   sampleVols, sampleReturns, sampleCount);
    }
}
