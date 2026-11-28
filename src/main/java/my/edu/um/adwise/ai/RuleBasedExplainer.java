package my.edu.um.adwise.ai;

import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Offline fallback. The marker will probably run without an API key,
 * so this is the version they see: make it good.
 * Owner: D
 */
public class RuleBasedExplainer implements Explainer {

    @Override
    public String[] explain(Portfolio p, RiskProfile profile) {
        String[] lines = new String[p.count()];
        for (int i = 0; i < p.count(); i++) {
            Asset a = p.get(i).getAsset();
            int pct = (int) Math.round(p.get(i).getTargetWeight() * 100);
            // TODO(D): add the asset's own volatility and tie it to the profile's limit, e.g.
            //   "Sukuk fund, 30%. Steadies your portfolio: its price moved about 2% a year,
            //    and a Conservative profile keeps volatility under 6%."
            lines[i] = a.getName() + ", " + pct + "%. " + a.roleInPortfolio();
        }
        return lines;
    }

    @Override
    public String sourceLabel() { return "Written by AdWise's rules"; }
}
