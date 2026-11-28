package my.edu.um.adwise.quant;

/**
 * Stand-alone check of the quant engine, run before the GUI exists.
 * Run its main method from your IDE.
 * Use 3 assets whose figures you have worked out by hand in a spreadsheet,
 * and screenshot the matching output for the report.
 * Owner: D
 */
public class QuantCheck {
    public static void main(String[] args) {
        // TODO(D):
        // 1. Build 3 assets with 13 hand-picked prices each.
        // 2. Print Stats.annualMeans and one cell of Stats.annualCovariance;
        //    compare with the spreadsheet (AVERAGE()*12, COVARIANCE.S()*12).
        // 3. Print the volatility of weights {0.4, 0.3, 0.3}.
        // 4. Run Optimizer with a Moderate profile; print weights, return, vol, Sharpe.
        // 5. Run it twice and confirm the same seed gives the same weights.
        System.out.println("QuantCheck: not written yet");
    }
}
