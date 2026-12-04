package my.edu.um.adwise.ai;

import java.io.IOException;

/**
 * Reads the 12 quiz answers and decides the investor's risk profile.
 * LlmProfiler asks the ILMU AI; RuleBasedProfiler uses the scoring rule offline.
 * Owner: D
 */
public interface Profiler {

    /**
     * questions[q] and chosen[q] are each question and the answer picked.
     * capacity and tolerance are the two part scores (6-30 each), and ruleLevel the
     * scoring rule's profile (0 Conservative, 1 Moderate, 2 Aggressive).
     * Throws IOException if it cannot decide.
     */
    ProfileAssessment assess(String[] questions, String[] chosen, int[] answers,
                             int capacity, int tolerance, int ruleLevel) throws IOException;

    String sourceLabel();
}
