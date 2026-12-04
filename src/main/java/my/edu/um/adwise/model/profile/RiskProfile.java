package my.edu.um.adwise.model.profile;

/**
 * Abstract parent of Conservative, Moderate and Aggressive.
 * The optimiser asks the profile for its limits and never checks which type it is.
 * Owner: B
 */
public abstract class RiskProfile {

    /** CONSERVATIVE, MODERATE or AGGRESSIVE, as stored in users.txt. */
    public abstract String name();

    /** Highest allowed annual volatility, e.g. 0.12 for 12%. */
    public abstract double maxVolatility();

    /** Highest allowed share in stocks + REITs, e.g. 0.60 for 60%. */
    public abstract double maxEquityShare();

    /** One sentence of advice shown on the dashboard and used by the explainer. */
    public abstract String getAdvice();

    /** How strongly this investor dislikes risk; higher means safer portfolios. */
    public abstract double riskAversion();

    /** 0 = Conservative, 1 = Moderate, 2 = Aggressive: how much risk the profile allows. */
    public int level() {
        if (name().equals("CONSERVATIVE")) return 0;
        if (name().equals("MODERATE")) return 1;
        return 2;
    }

    /** The profile for a level; anything below 0 counts as 0, above 2 as 2. */
    public static RiskProfile fromLevel(int level) {
        if (level <= 0) return new Conservative();
        if (level == 1) return new Moderate();
        return new Aggressive();
    }

    /** Reads the profile field of users.txt; "-" means no quiz taken yet. */
    public static RiskProfile fromName(String name) {
        if (name.equals("CONSERVATIVE")) return new Conservative();
        if (name.equals("MODERATE")) return new Moderate();
        if (name.equals("AGGRESSIVE")) return new Aggressive();
        return null;
    }
}
