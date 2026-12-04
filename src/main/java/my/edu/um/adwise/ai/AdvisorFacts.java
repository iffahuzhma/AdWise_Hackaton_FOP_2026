package my.edu.um.adwise.ai;

import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Holding;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.quant.Stats;

/**
 * Everything Ask AdWise may say about the investor, gathered by AdWiseApp before
 * each question. Both advisors answer from these facts only, so the AI never
 * has to guess a number. Fields are filled in by AdWiseApp.
 * Owner: D
 */
public class AdvisorFacts {
    public String username;
    public RiskProfile profile;           // null until the quiz is taken
    public boolean shariahOnly;
    public double cash;

    public Portfolio portfolio;           // null until they invest
    public double[] stats;                // {expected return, volatility, Sharpe} of the portfolio
    public double[] drift;                // current weight - target weight, per holding
    public double[] trades;               // units rebalancing would buy (+) or sell (-)
    public boolean needsRebalance;

    public double wealth;                 // cash + portfolio value
    public double nisab;
    public String nisabSource;
    public double zakatDue;

    public double riskFree;
    public String riskFreeSource;

    public Asset[] available;             // what they can pick on Build
    public ProfileAssessment assessment;  // from the quiz taken this session, or null

    /** The facts as plain text, for the AI's instructions. */
    public String toText() {
        String s = "Investor: " + username + ". Shariah-only mode: " + (shariahOnly ? "on" : "off") + ".\n";

        if (profile == null) {
            s += "Risk profile: not set yet (they have not taken the risk quiz).\n";
        } else {
            s += "Risk profile: " + titleCase(profile.name()) + " (volatility limit " + pct(profile.maxVolatility())
                    + " a year, shares and REITs at most " + pct(profile.maxEquityShare()) + "). "
                    + profile.getAdvice() + "\n";
        }
        if (assessment != null)
            s += "Why this profile (" + assessment.source + "): " + assessment.reason
                    + " Warnings: " + assessment.warnings + " " + assessment.note + "\n";
        s += "Cash: " + money(cash) + ".\n";

        if (portfolio == null) {
            s += "Portfolio: none yet.\n";
        } else {
            Portfolio p = portfolio;
            double gain = p.totalValue() - p.getInvested();
            s += "Portfolio: invested " + money(p.getInvested()) + " on " + p.getDate() + ", worth "
                    + money(p.totalValue()) + " now (" + (gain >= 0 ? "gain " : "loss ") + money(Math.abs(gain))
                    + "). Expected return " + pct(stats[0]) + " a year, volatility " + pct(stats[1])
                    + ", Sharpe ratio " + String.format("%.2f", stats[2]) + ", shares and REITs "
                    + pct(p.equityShare()) + ".\n"
                    + limitsText() + "\nHoldings:\n";
            for (int i = 0; i < p.count(); i++) {
                Holding h = p.get(i);
                Asset a = h.getAsset();
                s += "- " + a.getId() + " " + a.getName() + ": " + a.describe() + ", "
                        + (a.isShariahCompliant() ? "Shariah-compliant" : "NOT Shariah-compliant")
                        + ", risk " + a.riskCategory().toString().replace('_', ' ').toLowerCase()
                        + ", own volatility " + pct(ownVolatility(a)) + " a year"
                        + ", target " + pct(h.getTargetWeight()) + ", now " + pct(p.currentWeight(i))
                        + ", value " + money(h.currentValue()) + ". Role: " + a.roleInPortfolio() + "\n";
            }
            s += needsRebalance
                    ? "Rebalancing: at least one holding is more than 5 points off target. " + tradeText() + "\n"
                    : "Rebalancing: every holding is within 5 points of its target; nothing urgent.\n";
        }

        s += "Zakat estimate: wealth " + money(wealth) + "; nisab " + money(nisab) + " (" + nisabSource + "); "
                + (zakatDue > 0 ? "zakat due about " + money(zakatDue) + " (2.5%)"
                                : "below the nisab, so none due") + ". Zakat also needs one lunar year (haul).\n";
        s += "Risk-free return in the Sharpe ratio: " + riskFreeSource + ".\n";

        s += "Assets they can pick:";
        for (int i = 0; i < available.length; i++) {
            Asset a = available[i];
            s += (i == 0 ? " " : "; ") + a.getId() + " " + a.getName() + " (" + a.typeCode() + ", "
                    + (a.isShariahCompliant() ? "compliant" : "not compliant") + ")";
        }
        return s + ".\n";
    }

    /**
     * Says outright whether the whole portfolio is inside the profile's limits,
     * so the AI does not compare a single holding with a limit meant for the total.
     */
    String limitsText() {
        double vol = stats[1];
        double equity = portfolio.equityShare();
        return "Limits check (whole portfolio, not single holdings): volatility " + pct(vol)
                + (vol <= profile.maxVolatility() ? " is within" : " is ABOVE") + " the "
                + pct(profile.maxVolatility()) + " limit; shares and REITs together " + pct(equity)
                + (equity <= profile.maxEquityShare() + 0.0005 ? " are within" : " are ABOVE") + " the "
                + pct(profile.maxEquityShare()) + " limit. Single holdings have no limit except 40% each at "
                + "the time of investing.";
    }

    /** "Rebalancing would sell 25.49 units of STK1 (RM395.02) and buy ..." */
    public String tradeText() {
        String sells = "";
        String buys = "";
        for (int i = 0; i < portfolio.count(); i++) {
            Asset a = portfolio.get(i).getAsset();
            double rm = trades[i] * a.getPrices().latest();
            if (Math.abs(rm) < 0.01) continue;
            String part = a.getName() + " (" + money(Math.abs(rm)) + ")";
            if (trades[i] < 0) sells += (sells.isEmpty() ? "" : ", ") + part;
            else buys += (buys.isEmpty() ? "" : ", ") + part;
        }
        if (sells.isEmpty() && buys.isEmpty()) return "Rebalancing would change nothing.";
        return "Rebalancing would sell " + (sells.isEmpty() ? "nothing" : sells)
                + " and buy " + (buys.isEmpty() ? "nothing" : buys) + ".";
    }

    // ---------------- helpers, also used by RuleBasedAdvisor ----------------

    static double ownVolatility(Asset a) {
        if (a.getPrices() == null || a.getPrices().count() < 3) return 0;
        return Math.sqrt(Stats.annualCovariance(new Asset[] { a }, 1)[0][0]);
    }

    static String pct(double x) {
        return String.format("%.1f%%", x * 100);
    }

    static String money(double x) {
        return String.format("RM%,.2f", x);
    }

    static String titleCase(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
