package my.edu.um.adwise.quant;

import my.edu.um.adwise.exception.RiskLimitExceededException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Monte Carlo search for the portfolio that best suits the investor's risk
 * appetite and obeys every rule: the highest score = return - 1/2 x risk
 * aversion x volatility squared (the penalty is bigger for careful profiles).
 * Each proposal's Sharpe ratio is reported too.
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
        int equityCount = 0;                         // how many picks are shares or REITs
        for (int i = 0; i < n; i++) if (assets[i].isEquity()) equityCount++;

        for (int s = 0; s < simulations; s++) {
            // 1. how much goes into shares and REITs: a random amount up to the profile's
            //    limit. Drawing this first matters when most picks are shares: if all 21
            //    weights were random together, almost no draw would put the 70% a
            //    Conservative investor needs into the two or three safe assets.
            double equityShare;
            if (equityCount == 0) equityShare = 0;
            else if (equityCount == n) equityShare = 1;               // rejected below if over the limit
            else equityShare = rng.nextDouble() * profile.maxEquityShare();

            // 2. split each part randomly among its assets
            //    -log(random) gives mostly small numbers and a few big ones, so some
            //    draws lean heavily on 2 or 3 assets. Plain random numbers all land
            //    near the average, so almost no draw is mostly one asset.
            double equityTotal = 0, safeTotal = 0;
            for (int i = 0; i < n; i++) {
                w[i] = -Math.log(rng.nextDouble());
                if (assets[i].isEquity()) equityTotal += w[i]; else safeTotal += w[i];
            }
            boolean ok = true;
            double equity = 0;
            for (int i = 0; i < n; i++) {
                if (assets[i].isEquity()) w[i] = w[i] / equityTotal * equityShare;
                else w[i] = w[i] / safeTotal * (1 - equityShare);
                if (w[i] > MAX_WEIGHT) ok = false;              // 3. rule 4: max 40%
                if (assets[i].isEquity()) equity += w[i];
            }
            if (!ok || equity > profile.maxEquityShare()) continue;   // 4. rule 7: equity

            double vol = Stats.portfolioVolatility(w, cov, n);
            if (vol > profile.maxVolatility()) continue;        // 5. rule 7: volatility

            double ret = Stats.portfolioReturn(w, mu, n);
            double sharpe = (ret - riskFree) / vol;             // 6. Sharpe ratio
            double score = ret - 0.5 * profile.riskAversion() * vol * vol;   // risk appetite

            sampleVols[sampleCount] = vol;                      // 7. keep for the frontier chart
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
