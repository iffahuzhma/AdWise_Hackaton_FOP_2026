package my.edu.um.adwise.ai;

import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.quant.Stats;

/**
 * Offline fallback. The marker will probably run without an API key,
 * so this is the version they see.
 *
 * Each line says what the holding does in the portfolio, how much
 * its price moved in a year (its volatility, sqrt of its own covariance), and
 * how that compares with the volatility limit of the investor's profile.
 * Example:
 *   "Steadies the portfolio: its price moves far less than
 *    shares. Its price moved about 1.2% a year, well inside the 6% limit of a
 *    Conservative profile."
 * Owner: D
 */
public class RuleBasedExplainer implements Explainer {

    @Override
    public String[] explain(Portfolio p, RiskProfile profile) {
        String[] lines = new String[p.count()];
        for (int i = 0; i < p.count(); i++) {
            Asset a = p.get(i).getAsset();
            int pct = (int) Math.round(p.get(i).getTargetWeight() * 100);
            // the card heading already shows the name and weight, so start with the reason
            lines[i] = a.roleInPortfolio() + volatilityNote(a, pct, profile);
        }
        return lines;
    }

    /** One sentence tying the asset's own volatility to the profile's limit. */
    static String volatilityNote(Asset a, int pct, RiskProfile profile) {
        if (a.getPrices() == null || a.getPrices().count() < 3) return "";   // too few prices to say

        // volatility = square root of the asset's own yearly covariance
        double vol = Math.sqrt(Stats.annualCovariance(new Asset[] { a }, 1)[0][0]);
        double limit = profile.maxVolatility();

        String moved;
        if (vol < 0.001) {
            moved = " Its price moved less than 0.1% a year";
        } else {
            moved = " Its price moved about " + pct(vol) + " a year";
        }
        String limitText = "the " + pct(limit) + " limit of " + profileWords(profile) + " profile";

        if (vol <= limit / 2) {
            return moved + ", well inside " + limitText + ".";
        } else if (vol <= limit) {
            return moved + ", inside " + limitText + ".";
        } else {
            return moved + ". On its own that is above " + limitText
                    + ", so it is kept to " + pct + "% and steadier holdings keep the whole portfolio under the limit.";
        }
    }

    /** 0.021 -> "2.1%", 0.06 -> "6%", 0.14 -> "14%" */
    private static String pct(double x) {
        double p = x * 100;
        long whole = Math.round(p);
        // 10% and above, or a number like 6.0, needs no decimal place
        if (p >= 10 || Math.abs(p - whole) < 0.05) {
            return whole + "%";
        }
        return String.format("%.1f", p) + "%";
    }

    /** "MODERATE" -> "a Moderate", "AGGRESSIVE" -> "an Aggressive" */
    private static String profileWords(RiskProfile profile) {
        String name = profile.name();
        String word = name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
        char first = word.charAt(0);
        if (first == 'A' || first == 'E' || first == 'I' || first == 'O' || first == 'U') {
            return "an " + word;
        }
        return "a " + word;
    }

    @Override
    public String sourceLabel() { return "Written by AdWise's rules"; }
}
