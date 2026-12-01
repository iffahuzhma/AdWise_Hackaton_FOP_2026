package my.edu.um.adwise.model.profile;

/** Owner: B */
public class Conservative extends RiskProfile {
    @Override public String name() { return "CONSERVATIVE"; }
    @Override public double maxVolatility() { return 0.06; }
    @Override public double maxEquityShare() { return 0.30; }
    @Override public String getAdvice() { return "You value safety, so most of your money sits in steady funds."; }
    @Override public double riskAversion() { return 10.0; }
}
