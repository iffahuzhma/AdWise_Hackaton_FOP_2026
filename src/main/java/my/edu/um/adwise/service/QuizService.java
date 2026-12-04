package my.edu.um.adwise.service;

import my.edu.um.adwise.exception.InvalidInputException;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;

/**
 * The 12-question risk quiz, in two parts:
 *   questions 1-6  risk capacity:  how much risk the investor can afford
 *   questions 7-12 risk tolerance: how much risk they are comfortable with
 * Each answer is worth 1-5 points (option index + 1), so each part scores 6-30.
 *
 * The scoring rule follows the lower of the two parts, because someone who
 * likes risk but cannot afford a loss should still be careful. AdWiseApp asks
 * the AI for the final profile and uses this rule as the check and fallback.
 * Owner: B
 */
public class QuizService {
    public static final int CAPACITY_QUESTIONS = 6;     // the first 6; the rest are tolerance

    private static final String[] QUESTIONS = {
        // ---- risk capacity ----
        "How old are you?",
        "When will you need most of this money?",
        "Apart from this money, how many months of expenses do you have saved for emergencies?",
        "How steady is your income or allowance?",
        "How much of your monthly income goes to debt repayments (PTPTN, car, credit card)?",
        "What share of your total savings is this investment?",
        // ---- risk tolerance ----
        "Your portfolio falls 20% in a month. What do you do?",
        "What is your main goal?",
        "How much investing have you done before?",
        "Which one-year result would you choose?",
        "How well do you understand how sukuk, unit trusts and shares work?",
        "Your investment shows no gain for two years. How do you feel?"
    };

    private static final String[][] OPTIONS = {
        { "55 or older", "45-54", "35-44", "25-34", "Under 25" },
        { "Within 1 year", "In 1-2 years", "In 3-5 years", "In 6-10 years", "Not for over 10 years" },
        { "None", "Less than 1 month", "1-3 months", "3-6 months", "More than 6 months" },
        { "Very unsteady", "Unsteady", "Average", "Steady", "Very steady" },
        { "More than half", "A third to a half", "A fifth to a third", "Less than a fifth", "I have no debts" },
        { "Nearly all of it", "About three quarters", "About half", "About a quarter", "Less than a tenth" },

        { "Sell everything", "Sell some", "Do nothing", "Buy a little more", "Buy a lot more" },
        { "Keep my money safe", "Earn a little more than savings", "Balance safety and growth",
          "Grow my money", "Grow it as fast as possible" },
        { "None", "Only savings accounts", "Unit trusts or ASB", "Some shares", "Many shares" },
        { "Earn 3%, with no chance of a loss", "Earn up to 6%, but maybe lose 2%",
          "Earn up to 10%, but maybe lose 6%", "Earn up to 15%, but maybe lose 12%",
          "Earn up to 25%, but maybe lose 20%" },
        { "Not at all", "A little", "Somewhat", "Well", "Very well" },
        { "I would stop investing", "Very worried", "Uneasy, but I would wait",
          "Fine: growth takes time", "Fine, and I would add more" }
    };

    public String[] questions() { return QUESTIONS; }

    public String[] options(int question) { return OPTIONS[question]; }

    /**
     * Checks that every question has an answer, saves the total score on the
     * investor, and returns the profile the scoring rule gives.
     * answers[q] is the chosen option index 0-4, or -1 if unanswered.
     */
    public RiskProfile submit(Investor investor, int[] answers) throws InvalidInputException {
        if (answers == null || answers.length != QUESTIONS.length)
            throw new InvalidInputException("Answer all " + QUESTIONS.length + " questions.");
        for (int q = 0; q < answers.length; q++)
            if (answers[q] < 0 || answers[q] >= OPTIONS[q].length)
                throw new InvalidInputException("Question " + (q + 1) + " has no answer.");

        RiskProfile profile = ruleProfile(capacityScore(answers), toleranceScore(answers));
        investor.setQuizScore(capacityScore(answers) + toleranceScore(answers));
        investor.setProfile(profile);
        return profile;
    }

    /** Points for questions 1-6, from 6 to 30. */
    public static int capacityScore(int[] answers) {
        int score = 0;
        for (int q = 0; q < CAPACITY_QUESTIONS; q++) score += answers[q] + 1;
        return score;
    }

    /** Points for questions 7-12, from 6 to 30. */
    public static int toleranceScore(int[] answers) {
        int score = 0;
        for (int q = CAPACITY_QUESTIONS; q < answers.length; q++) score += answers[q] + 1;
        return score;
    }

    /** The lower of the two parts' profiles. */
    public static RiskProfile ruleProfile(int capacity, int tolerance) {
        int level = Math.min(levelFor(capacity), levelFor(tolerance));
        return RiskProfile.fromLevel(level);
    }

    /** One part's score: 6-13 is 0 (Conservative), 14-21 is 1 (Moderate), 22-30 is 2 (Aggressive). */
    static int levelFor(int partScore) {
        if (partScore <= 13) return 0;
        if (partScore <= 21) return 1;
        return 2;
    }

    /** The text of each chosen option, for the AI and the assessment. */
    public String[] chosen(int[] answers) {
        String[] out = new String[answers.length];
        for (int q = 0; q < answers.length; q++) out[q] = OPTIONS[q][answers[q]];
        return out;
    }
}
