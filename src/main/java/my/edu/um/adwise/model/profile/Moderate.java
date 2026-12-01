package my.edu.um.adwise.model.profile;

/** Owner: B */
public class Moderate extends RiskProfile {
    @Override public String name() { return "MODERATE"; }
    @Override public double maxVolatility() { return 0.12; }
    @Override public double maxEquityShare() { return 0.60; }
    @Override public String getAdvice() { return "You balance growth and safety, accepting some ups and downs."; }
    @Override public double riskAversion() { return 4.0; }
}
