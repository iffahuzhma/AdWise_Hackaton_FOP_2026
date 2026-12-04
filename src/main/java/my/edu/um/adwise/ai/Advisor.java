package my.edu.um.adwise.ai;

import java.io.IOException;

/**
 * Answers the investor's questions on the Ask AdWise screen.
 * LlmAdvisor asks the ILMU AI; RuleBasedAdvisor answers offline from keywords.
 * Owner: D
 */
public interface Advisor {

    /**
     * Answers turns[n-1], the newest question. turns[0..n-2] are the earlier
     * questions and answers, oldest first (question, answer, question, ...).
     * Throws IOException if it cannot answer.
     */
    String answer(AdvisorFacts facts, String[] turns, int n) throws IOException;

    /** Shown under each answer, e.g. "Answered by AI". */
    String sourceLabel();
}
