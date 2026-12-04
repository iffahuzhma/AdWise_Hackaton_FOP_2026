package my.edu.um.adwise.ai;

import java.io.IOException;

import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Asks the ILMU AI to read all 12 quiz answers and pick the risk profile.
 * It runs at temperature 0 so the same answers give the same profile as far as
 * possible, and must reply in a fixed format that is checked line by line.
 * AdWiseApp keeps its choice within one step of the scoring rule.
 * Owner: D
 */
public class LlmProfiler implements Profiler {
    private final IlmuClient ilmu;

    public LlmProfiler(IlmuClient ilmu) {
        this.ilmu = ilmu;
    }

    static final String RULES =
            "You are the risk profiler of AdWise, a Shariah-aware robo-advisor simulator for students in "
            + "Malaysia (educational, not financial advice). From the investor's 12 quiz answers, choose ONE "
            + "risk profile:\n"
            + "CONSERVATIVE: portfolio volatility up to 6% a year, at most 30% in shares and REITs.\n"
            + "MODERATE: volatility up to 12% a year, at most 60% in shares and REITs.\n"
            + "AGGRESSIVE: volatility up to 20% a year, at most 90% in shares and REITs.\n"
            + "Questions 1-6 measure risk capacity (what they can afford); 7-12 measure risk tolerance (how "
            + "they feel). When the two disagree, follow the lower: never give a profile they cannot afford. "
            + "Someone with no emergency savings, or who needs the money within a year, should normally be "
            + "CONSERVATIVE. Three months or more of emergency savings is healthy, not a weakness.\n"
            + "Use the two scores given: a higher score means more capacity or more tolerance. Describe "
            + "their answers accurately; do not call a score low if it is the higher of the two.\n"
            + "Reply in plain text, in exactly these four lines and nothing else:\n"
            + "PROFILE: CONSERVATIVE or MODERATE or AGGRESSIVE\n"
            + "REASON: one or two sentences that refer to their answers\n"
            + "WARNINGS: one sentence on anything to fix before investing, or None.\n"
            + "SUITS: one sentence on what kind of AdWise portfolio suits them, naming only these asset types: "
            + "sukuk funds, money market funds, Shariah-compliant shares, REITs";

    @Override
    public ProfileAssessment assess(String[] questions, String[] chosen, int[] answers,
                                    int capacity, int tolerance, int ruleLevel) throws IOException {
        String user = "The investor's answers:\n";
        for (int q = 0; q < questions.length; q++)
            user += (q + 1) + ". " + questions[q] + " -> " + chosen[q] + "\n";
        // state the comparisons in words: a small model reads facts better than it compares numbers
        String lower = capacity < tolerance ? "risk capacity is the LOWER part, so it limits the profile"
                     : capacity > tolerance ? "risk tolerance is the LOWER part, so it limits the profile"
                     : "the two parts are equal";
        String savings = answers[2] == 0 ? "none (a warning sign)"
                       : answers[2] == 1 ? "thin (under a month)"
                       : answers[2] == 2 ? "adequate (1-3 months)" : "healthy (3 months or more)";
        user += "Facts worked out by AdWise (use them as given): risk capacity " + capacity + "/30, risk tolerance "
                + tolerance + "/30; " + lower + ". Emergency savings: " + savings + ". AdWise's scoring rule "
                + "gives " + RiskProfile.fromLevel(ruleLevel).name() + ".";

        String reply = ilmu.chat(RULES, new String[] { user }, 1, 350, 0);
        return parse(reply, sourceLabel());
    }

    /** Reads the four lines; throws IOException if the profile line is missing or unknown. */
    public static ProfileAssessment parse(String reply, String source) throws IOException {
        ProfileAssessment a = new ProfileAssessment();
        String[] lines = reply.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].replace("**", "").trim();
            String upper = line.toUpperCase();
            if (upper.startsWith("PROFILE:"))  a.profile = RiskProfile.fromName(after(line).toUpperCase());
            else if (upper.startsWith("REASON:"))   a.reason = after(line);
            else if (upper.startsWith("WARNINGS:")) a.warnings = after(line);
            else if (upper.startsWith("SUITS:"))    a.suits = after(line);
        }
        if (a.profile == null) throw new IOException("The AI gave no valid PROFILE line");
        if (a.reason.isEmpty()) throw new IOException("The AI gave no REASON line");
        if (a.warnings.isEmpty()) a.warnings = "None.";
        a.source = source;
        return a;
    }

    /** The text after the first colon, without trailing full stops on single words. */
    private static String after(String line) {
        String s = line.substring(line.indexOf(':') + 1).trim();
        if (!s.contains(" ") && s.endsWith(".") && !s.equalsIgnoreCase("None.")) s = s.substring(0, s.length() - 1);
        return s;
    }

    @Override
    public String sourceLabel() { return "Decided by AI (ILMU " + ilmu.getModel() + ")"; }
}
