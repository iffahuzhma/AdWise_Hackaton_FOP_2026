package my.edu.um.adwise.ai;

import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Portfolio;

/**
 * Offline fallback for Ask AdWise: no AI, just keywords. It looks for words such
 * as "zakat", "rebalance" or "sukuk" in the question and answers from the
 * investor's facts, so it still works with no API key or no internet.
 * It understands a few Malay words too (beli, jual, untung, risiko, apa itu).
 * Owner: D
 */
public class RuleBasedAdvisor implements Advisor {

    @Override
    public String answer(AdvisorFacts f, String[] turns, int n) {
        String q = turns[n - 1].toLowerCase().trim();

        if (q.isEmpty() || isGreeting(q) || has(q, "help", "what can you", "tolong"))
            return help();

        boolean definition = has(q, "what is", "what's", "what are", "what does", "meaning",
                "explain", "apa itu", "maksud", "define");
        String term = glossaryTerm(q);
        if (definition && term != null) return glossary(term, f);

        if (has(q, "zakat", "nisab", "haul")) return zakat(f);
        if (has(q, "rebalanc", "drift", "off target", "imbang")) return rebalance(f);
        if (asksForTip(q)) return noTips();

        int holding = holdingIn(q, f.portfolio);
        if (holding >= 0) return whyHolding(f, holding);

        boolean aboutMine = has(q, "my ", "mine", "portfolio", "saya");
        if (aboutMine && has(q, "shariah", "syariah", "halal", "compliant", "patuh")) return shariah(f);
        if (term != null) return glossary(term, f);
        if (has(q, "risk", "profile", "limit", "volatil", "safe", "quiz", "risiko")) return riskProfile(f);
        if (has(q, "gain", "profit", "loss", "return", "worth", "value", "perform", "untung", "rugi"))
            return performance(f);
        if (has(q, "cash", "money left", "invest more", "baki")) return cash(f);
        if (has(q, "shariah", "syariah", "halal", "compliant", "patuh")) return shariah(f);

        return "I'm the offline helper, so I only understand questions about your portfolio, risk "
                + "profile, rebalancing, zakat and Islamic finance terms. Try: \"Is my portfolio too risky?\", "
                + "\"Do I need to pay zakat?\" or \"What is a sukuk?\"";
    }

    // ---------------- answers ----------------

    private static String help() {
        return "Assalamualaikum! I can explain your AdWise portfolio and risk profile, whether you "
                + "should rebalance, your zakat estimate, and terms such as sukuk, REIT, volatility or the "
                + "Sharpe ratio. I can't tell you what to buy or sell: AdWise is an educational simulator.";
    }

    private static String noTips() {
        return "I can't tell you to buy or sell anything or say where prices will go: AdWise is an "
                + "educational simulator, not financial advice. What AdWise does is pick the weights for "
                + "the assets you choose, within your risk profile's limits, aiming for the best balance of "
                + "return and risk for your profile. For personal advice, speak to a licensed adviser.";
    }

    private static String zakat(AdvisorFacts f) {
        String s = "Your wealth in AdWise is " + AdvisorFacts.money(f.wealth) + " (cash plus portfolio). "
                + "The nisab is " + AdvisorFacts.money(f.nisab) + ", from " + f.nisabSource + ". ";
        if (f.zakatDue > 0)
            s += "You are above it, so zakat would be about " + AdvisorFacts.money(f.zakatDue)
                    + " (2.5%), if you have held this wealth for one lunar year (haul).";
        else
            s += "You are at " + AdvisorFacts.pct(f.wealth / f.nisab) + " of it, so no zakat is due yet. "
                    + "Zakat of 2.5% starts once wealth at or above the nisab has been held for one lunar year (haul).";
        return s + " This is an estimate: check with your state zakat body.";
    }

    private static String rebalance(AdvisorFacts f) {
        if (f.portfolio == null) return "You have no portfolio yet, so there is nothing to rebalance. "
                + "Build one first, then come back when prices have moved.";
        Portfolio p = f.portfolio;
        String off = "";
        for (int i = 0; i < p.count(); i++)
            if (Math.abs(f.drift[i]) > 0.05)
                off += (off.isEmpty() ? "" : ", ") + p.get(i).getAsset().getName() + " ("
                        + String.format("%+.1f", f.drift[i] * 100) + " points)";
        if (off.isEmpty())
            return "Every holding is within 5 points of its target weight, so there is no need to "
                    + "rebalance now. AdWise flags it on the Dashboard once a price move pushes a holding "
                    + "further than that.";
        return "Yes, it's a good time to look: " + off + " moved more than 5 points from target. "
                + f.tradeText() + " That brings every holding back to the weights the optimiser chose for "
                + "your risk profile. You can see the details on the Rebalance screen.";
    }

    private static String whyHolding(AdvisorFacts f, int i) {
        Portfolio p = f.portfolio;
        Asset a = p.get(i).getAsset();
        int target = (int) Math.round(p.get(i).getTargetWeight() * 100);
        return a.getName() + " is " + AdvisorFacts.pct(p.currentWeight(i)) + " of your portfolio (target "
                + target + "%). " + a.roleInPortfolio()
                + RuleBasedExplainer.volatilityNote(a, target, f.profile)
                + " The optimiser chose this weight because, together with your other holdings, it gave "
                + "the best balance of return and risk for your profile inside its limits.";
    }

    private static String riskProfile(AdvisorFacts f) {
        if (f.profile == null) return "You haven't taken the risk quiz yet. Its 12 questions set your "
                + "profile (Conservative, Moderate or Aggressive), and with it how much your portfolio may swing.";
        String s = "You are " + AdvisorFacts.titleCase(f.profile.name()) + ": your portfolio may swing up to "
                + AdvisorFacts.pct(f.profile.maxVolatility()) + " a year, with at most "
                + AdvisorFacts.pct(f.profile.maxEquityShare()) + " in shares and REITs. ";
        if (f.portfolio == null) return s + "Build a portfolio and AdWise will keep it inside those limits.";
        boolean inside = f.stats[1] <= f.profile.maxVolatility();
        return s + "Yours swings about " + AdvisorFacts.pct(f.stats[1]) + " a year with "
                + AdvisorFacts.pct(f.portfolio.equityShare()) + " in shares and REITs, so it is "
                + (inside ? "inside your limit." : "above your limit now, because prices moved. "
                           + "Rebalancing brings it back.");
    }

    private static String performance(AdvisorFacts f) {
        if (f.portfolio == null) return "You haven't invested yet: you have " + AdvisorFacts.money(f.cash)
                + " in cash. Build a portfolio to start.";
        Portfolio p = f.portfolio;
        double gain = p.totalValue() - p.getInvested();
        return "You invested " + AdvisorFacts.money(p.getInvested()) + " on " + p.getDate() + " and it is worth "
                + AdvisorFacts.money(p.totalValue()) + " now, " + (gain >= 0 ? "a gain of " : "a loss of ")
                + AdvisorFacts.money(Math.abs(gain)) + ". From past prices its expected return is "
                + AdvisorFacts.pct(f.stats[0]) + " a year, but past prices do not promise future returns.";
    }

    private static String cash(AdvisorFacts f) {
        return "You have " + AdvisorFacts.money(f.cash) + " in cash. To invest more, build a new portfolio "
                + "on the Build screen: your current one is sold back into cash first, so nothing is lost.";
    }

    private static String shariah(AdvisorFacts f) {
        String s = "AdWise takes each share's Shariah status from the Securities Commission Malaysia's list, "
                + "which is updated every May and November. Shariah-only mode is "
                + (f.shariahOnly ? "on, so you only see and pick compliant assets." : "off, so you also see non-compliant assets.");
        if (f.portfolio == null) return s;
        int not = 0;
        for (int i = 0; i < f.portfolio.count(); i++)
            if (!f.portfolio.get(i).getAsset().isShariahCompliant()) not++;
        return s + (not == 0 ? " Every holding in your portfolio is on the compliant list."
                             : " " + not + " of your holdings are not on the compliant list.");
    }

    // ---------------- glossary ----------------

    private static final String[] TERMS = { "sukuk", "reit", "money market", "sharpe", "opr", "volatil",
            "shariah", "riba", "diversif", "nisab", "equity" };

    private static String glossaryTerm(String q) {
        for (int i = 0; i < TERMS.length; i++) {
            // short terms must be whole words: "opr" is inside "property"
            boolean found = TERMS[i].length() <= 4 ? hasWord(q, TERMS[i]) : q.contains(TERMS[i]);
            if (found) return TERMS[i];
        }
        if (q.contains("syariah") || q.contains("halal")) return "shariah";
        if (q.contains("risk-free") || q.contains("risk free")) return "opr";
        return null;
    }

    private static String glossary(String term, AdvisorFacts f) {
        switch (term) {
            case "sukuk":
                return "Sukuk are Islamic bonds. Instead of earning interest (riba, which Islam forbids), "
                        + "holders own a share of a real asset or project and receive part of the profit or rent it "
                        + "earns. A sukuk fund holds many of them, so its price moves very little.";
            case "reit":
                return "A REIT (real estate investment trust) owns property such as malls and offices and pays "
                        + "most of the rent to its investors. An Islamic REIT limits rent from businesses that are "
                        + "not Shariah-compliant. AdWise counts REITs with shares as equity.";
            case "money market":
                return "A money market fund puts money into very short-term deposits and papers (Islamic ones "
                        + "use Islamic deposits). Its price barely moves, so it works as a safe place to keep cash.";
            case "sharpe":
                return "The Sharpe ratio is (expected return - risk-free return) / volatility: how much extra "
                        + "return you get for each unit of risk. AdWise uses " + f.riskFreeSource
                        + " as the risk-free return and shows the ratio for every proposal. Its optimiser picks "
                        + "the mix with the best balance of return and risk for your profile, which usually "
                        + "has a high Sharpe ratio.";
            case "opr":
                return "The OPR (Overnight Policy Rate) is the interest rate Bank Negara Malaysia sets. AdWise "
                        + "uses it as the risk-free return, what you could earn without taking risk: "
                        + f.riskFreeSource + ".";
            case "volatil":
                return "Volatility is how much a price swings in a year: the standard deviation of its monthly "
                        + "returns, scaled to a year. A sukuk fund might swing under 1%, a share 10% or more. "
                        + "Your risk profile sets the most your whole portfolio may swing.";
            case "shariah":
            case "riba":
                return "A Shariah-compliant investment avoids riba (interest), gharar (excessive uncertainty) and "
                        + "businesses such as alcohol, gambling and conventional banking. For shares, AdWise uses "
                        + "the Securities Commission Malaysia's list of Shariah-compliant securities.";
            case "diversif":
                return "Diversification means spreading money across assets that don't move together, so one "
                        + "bad month hurts less. That's why AdWise needs at least 3 assets and caps each at 40%.";
            case "nisab":
                return "The nisab is the least wealth on which zakat is due, worth 85 g of gold. AdWise uses "
                        + f.nisabSource + ": " + AdvisorFacts.money(f.nisab) + ".";
            default:   // equity
                return "Equity means owning part of a company (shares) or of property (REITs). It can grow most "
                        + "but swings the most, so your risk profile caps how much of it you hold.";
        }
    }

    // ---------------- reading the question ----------------

    private static boolean has(String q, String... words) {
        for (int i = 0; i < words.length; i++) if (q.contains(words[i])) return true;
        return false;
    }

    /** True if word (or word + "s") is a whole word of q, so "tip" does not match "multiple". */
    private static boolean hasWord(String q, String word) {
        String[] words = q.split("[^a-z0-9]+");
        for (int i = 0; i < words.length; i++)
            if (words[i].equals(word) || words[i].equals(word + "s")) return true;
        return false;
    }

    private static boolean isGreeting(String q) {
        return q.equals("hi") || q.equals("hello") || q.equals("hai") || q.startsWith("salam")
                || q.startsWith("assalam");
    }

    private static boolean asksForTip(String q) {
        if (has(q, "should i buy", "should i sell", "buy more", "sell my", "which stock", "which share",
                "recommend", "go up", "go down", "predict", "forecast")) return true;
        String[] words = { "tip", "tips", "beli", "jual", "naik", "turun" };   // whole words only
        for (int i = 0; i < words.length; i++) if (hasWord(q, words[i])) return true;
        return false;
    }

    /**
     * The holding the question is about, or -1: its code ("SUK1"), a word of its
     * name ("utilities"), or its kind ("sukuk", "reit", "money market", "share").
     */
    private static int holdingIn(String q, Portfolio p) {
        if (p == null) return -1;
        for (int i = 0; i < p.count(); i++) {
            Asset a = p.get(i).getAsset();
            if (q.contains(a.getId().toLowerCase())) return i;
            String[] words = a.getName().toLowerCase().split(" ");
            for (int w = 0; w < words.length; w++)
                if (words[w].length() >= 5 && !isCommonWord(words[w]) && q.contains(words[w])) return i;
        }
        for (int i = 0; i < p.count(); i++) {
            String type = p.get(i).getAsset().typeCode();
            if (type.equals("BOND") && q.contains("sukuk")) return i;
            if (type.equals("REIT") && hasWord(q, "reit")) return i;
            if (type.equals("MMF") && (q.contains("money market") || hasWord(q, "mmf"))) return i;
            if (type.equals("STOCK") && (q.contains("share") || q.contains("stock") || q.contains("saham")))
                return i;
        }
        return -1;
    }

    /** Words in many names that do not pick out one asset. */
    private static boolean isCommonWord(String w) {
        return w.equals("sample") || w.equals("islamic") || w.equals("fund") || w.equals("berhad")
                || w.equals("market") || w.equals("money") || w.equals("malaysia");
    }

    @Override
    public String sourceLabel() { return "Answered by AdWise's rules (offline)"; }
}
