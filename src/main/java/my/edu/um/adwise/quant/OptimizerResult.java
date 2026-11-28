package my.edu.um.adwise.quant;

/**
 * What the optimiser found: the best weights, their figures, and every valid
 * sample (for the efficient-frontier chart).
 * Owner: B
 */
public class OptimizerResult {
    public final double[] weights;
    public final double expectedReturn;
    public final double volatility;
    public final double sharpe;

    public final double[] sampleVols;      // x-axis of the frontier chart
    public final double[] sampleReturns;   // y-axis
    public final int sampleCount;

    public OptimizerResult(double[] weights, double expectedReturn, double volatility, double sharpe,
                           double[] sampleVols, double[] sampleReturns, int sampleCount) {
        this.weights = weights;
        this.expectedReturn = expectedReturn;
        this.volatility = volatility;
        this.sharpe = sharpe;
        this.sampleVols = sampleVols;
        this.sampleReturns = sampleReturns;
        this.sampleCount = sampleCount;
    }
}
