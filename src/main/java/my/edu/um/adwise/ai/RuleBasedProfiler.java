package my.edu.um.adwise.ai;

import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Offline fallback: the profile is the scoring rule's (the lower of risk capacity
 * and risk tolerance), and the reasons and warnings come from the answers.
 * Owner: D
 */
public class RuleBasedProfiler implements Profiler {

    @Override
    public ProfileAssessment assess(String[] questions, String[] chosen, int[] answers,
                                    int capacity, int tolerance, int ruleLevel) {
        ProfileAssessment a = new ProfileAssessment();
        a.profile = RiskProfile.fromLevel(ruleLevel);
        String name = AdvisorFacts.titleCase(a.profile.name());

        a.reason = "Your risk capacity scores " + capacity + " of 30 (age, when you need the money, "
                + "savings, income, debts) and your risk tolerance " + tolerance + " of 30 (how you react to "
                + "losses and what you want). AdWise follows the lower of the two, which gives " + name + ".";

        // answer 0 is the riskiest situation on each capacity question
        String w = "";
        if (answers[1] == 0) w += "Money you need within a year is safer in cash or a money market fund. ";
        if (answers[2] == 0) w += "Build an emergency fund of 3 to 6 months' expenses before investing more. ";
        if (answers[4] == 0) w += "Your debt repayments are high: paying off costly debt first usually beats investing. ";
        if (answers[5] == 0) w += "Investing nearly all your savings leaves you no buffer. ";
        a.warnings = w.isEmpty() ? "None." : w.trim();

        a.suits = suits(ruleLevel);
        a.source = sourceLabel();
        return a;
    }

    /** What kind of AdWise portfolio fits each profile. */
    static String suits(int level) {
        if (level == 0) return "Mostly sukuk and money market funds, with a small share in Shariah-compliant shares and REITs.";
        if (level == 1) return "A balance of sukuk with Shariah-compliant shares and REITs, up to 60% in shares and REITs.";
        return "Mostly Shariah-compliant shares and REITs, with some sukuk to soften falls.";
    }

    @Override
    public String sourceLabel() { return "Decided by AdWise's scoring rule (offline)"; }
}
