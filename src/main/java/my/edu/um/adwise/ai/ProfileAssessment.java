package my.edu.um.adwise.ai;

import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * The result of assessing the risk quiz: the profile, why, anything to fix first,
 * and what kind of portfolio suits the investor. Filled in by a Profiler.
 * Owner: D
 */
public class ProfileAssessment {
    public RiskProfile profile;
    public String reason = "";
    public String warnings = "";          // "None." if there is nothing to fix
    public String suits = "";
    public String source = "";            // who decided, e.g. "Decided by AI (ILMU ...)"
    public String note = "";              // set if AdWise had to adjust the AI's choice
    public String ruleCheck = "";         // the scoring rule's own result, shown for comparison
}
