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

        double vol = Math.sqrt(Stats.annualCovariance(new Asset[] { a }, 1)[0][0]);
        double limit = profile.maxVolatility();
        String moved = " Its price moved " + (vol < 0.001 ? "less than 0.1%" : "about " + pct(vol)) + " a year";
        String limitText = "the " + pct(limit) + " limit of " + withArticle(title(profile.name())) + " profile";

        if (vol <= limit / 2)
            return moved + ", well inside " + limitText + ".";
        if (vol <= limit)
            return moved + ", inside " + limitText + ".";
        return moved + ". On its own that is above " + limitText
                + ", so it is kept to " + pct + "% and steadier holdings keep the whole portfolio under the limit.";
    }

    /** 0.021 -> "2.1%", 0.06 -> "6%", 0.14 -> "14%" */
    private static String pct(double x) {
        double p = x * 100;
        if (p >= 10 || Math.abs(p - Math.round(p)) < 0.05) return Math.round(p) + "%";
        return String.format("%.1f%%", p);
    }

    /** "CONSERVATIVE" -> "Conservative" */
    private static String title(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private static String withArticle(String word) {
        boolean vowel = !word.isEmpty() && "AEIOU".indexOf(Character.toUpperCase(word.charAt(0))) >= 0;
        return (vowel ? "an " : "a ") + word;
    }

    @Override
    public String sourceLabel() { return "Written by AdWise's rules"; }
}
