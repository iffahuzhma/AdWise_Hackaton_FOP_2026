package my.edu.um.adwise.ai;

import java.io.IOException;

import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Writes the plain-language "why" for each holding.
 * PortfolioView shows lines[i] on the card of holding i.
 * Owner: D
 */
public interface Explainer {

    /** One line per holding, in holding order. Throws IOException if it cannot answer. */
    String[] explain(Portfolio portfolio, RiskProfile profile) throws IOException;

    /** Shown under the cards, e.g. "Written by AI" or "Written by rules". */
    String sourceLabel();
}
