package my.edu.um.adwise.model.profile;

/** Owner: B */
public class Aggressive extends RiskProfile {
    @Override public String name() { return "AGGRESSIVE"; }
    @Override public double maxVolatility() { return 0.20; }
    @Override public double maxEquityShare() { return 0.90; }
    @Override public String getAdvice() { return "You aim for growth and accept large swings along the way."; }
    @Override public double riskAversion() { return 1.5; }
}
