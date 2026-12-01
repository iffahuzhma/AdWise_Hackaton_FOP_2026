package my.edu.um.adwise.quant;

import my.edu.um.adwise.model.asset.Asset;

/**
 * Annualised statistics from monthly prices, using only arrays and loops.
 * Owner: B
 */
public class Stats {
    public static final int MONTHS_PER_YEAR = 12;

    /** mu[i] = 12 x mean monthly return of asset i. */
    public static double[] annualMeans(Asset[] assets, int n) {
        double[] mu = new double[n];

        for (int i = 0; i < n; i++) {
            double[] r = assets[i].getPrices().monthlyReturns();
            if (r.length == 0) {          // fewer than 2 prices: nothing to average
                mu[i] = 0;
                continue;
            }

            double sum = 0;
            for (int t = 0; t < r.length; t++) {
                sum += r[t];
            }
            mu[i] = (sum / r.length) * MONTHS_PER_YEAR;
        }
        return mu;
    }

    /**
     * cov[i][j] = 12 x sample covariance of monthly returns of assets i and j
     * (divide by m - 1). Use only the most recent m returns that every asset has.
     */
    public static double[][] annualCovariance(Asset[] assets, int n) {
        // TODO(B): nested loops over i, j and the returns.
        return new double[n][n];
    }

    /** w . mu */
    public static double portfolioReturn(double[] w, double[] mu, int n) {
        double r = 0;
        for (int i = 0; i < n; i++) r += w[i] * mu[i];
        return r;
    }

    /** sqrt(w^T . cov . w) */
    public static double portfolioVolatility(double[] w, double[][] cov, int n) {
        double var = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                var += w[i] * cov[i][j] * w[j];
        return Math.sqrt(Math.max(var, 0));
    }
}
