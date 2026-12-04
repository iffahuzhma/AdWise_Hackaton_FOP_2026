package my.edu.um.adwise.ai;

import java.io.IOException;

import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Holding;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Asks the ILMU AI for one line per holding, through IlmuClient.
 *
 * Any failure (no key, no network, timeout, bad reply) throws IOException, and
 * AdWiseApp falls back to RuleBasedExplainer, so the demo never breaks.
 * Owner: D
 */
public class LlmExplainer implements Explainer {
    private final IlmuClient ilmu;

    public LlmExplainer(IlmuClient ilmu) {
        this.ilmu = ilmu;
    }

    public boolean isConfigured() {
        return ilmu.isConfigured();
    }

    @Override
    public String[] explain(Portfolio p, RiskProfile profile) throws IOException {
        String text = ilmu.chat(SYSTEM_PROMPT, buildPrompt(p, profile), 600);
        return matchLines(text, p);
    }

    // ---------------- request ----------------

    private static final String SYSTEM_PROMPT =
            "You explain a student's simulated investment portfolio in plain English. "
            + "This is an educational simulator, not financial advice: explain why each holding "
            + "fits, never tell the user to buy or sell. Reply with exactly one line per holding, "
            + "in the form ID: reason. Use the IDs given. Keep each line under 30 words. "
            + "No other text.";

    /** Lists each holding with its type, weight and risk, plus the profile's limits. */
    String buildPrompt(Portfolio p, RiskProfile profile) {
        String s = "Risk profile: " + profile.name()
                + " (max volatility " + pct(profile.maxVolatility())
                + ", max equity " + pct(profile.maxEquityShare()) + ").\n"
                + "Profile advice: " + profile.getAdvice() + "\nHoldings:\n";
        for (int i = 0; i < p.count(); i++) {
            Holding h = p.get(i);
            Asset a = h.getAsset();
            s += a.getId() + " | " + a.getName() + " | " + a.typeCode()
                    + " | risk " + a.riskCategory()
                    + " | " + (a.isShariahCompliant() ? "Shariah-compliant" : "not Shariah-compliant")
                    + " | target weight " + pct(h.getTargetWeight()) + "\n";
        }
        return s;
    }

    // ---------------- response ----------------

    /** One explanation per holding, matched by "ID:"; throws if any holding is missing. */
    static String[] matchLines(String text, Portfolio p) throws IOException {
        String[] lines = text.split("\n");
        String[] out = new String[p.count()];
        for (int i = 0; i < p.count(); i++) {
            String id = p.get(i).getAsset().getId();
            for (int j = 0; j < lines.length && out[i] == null; j++) {
                String line = stripMarkers(lines[j]);
                if (line.toUpperCase().startsWith(id.toUpperCase() + ":"))
                    out[i] = line.substring(id.length() + 1).trim();
            }
            if (out[i] == null || out[i].isEmpty())
                throw new IOException("No explanation for " + id);
        }
        return out;
    }

    /** Removes list bullets and bold markers such as "- **TNB**: ...". */
    private static String stripMarkers(String line) {
        line = line.trim();
        while (line.startsWith("-") || line.startsWith("*") || line.startsWith("•"))
            line = line.substring(1).trim();
        return line.replace("**", "").trim();
    }

    private static String pct(double x) {
        return Math.round(x * 100) + "%";
    }

    @Override
    public String sourceLabel() { return "Written by AI (ILMU " + ilmu.getModel() + ")"; }
}
