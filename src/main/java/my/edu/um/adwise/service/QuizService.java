package my.edu.um.adwise.service;

import my.edu.um.adwise.exception.InvalidInputException;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;

/**
 * The five-question risk quiz. Each answer is worth 1-5 points (option index + 1),
 * so scores run from 5 to 25. Owner: B
 */
public class QuizService {

    private static final String[] QUESTIONS = {
        "How long do you plan to keep this money invested?",
        "Your portfolio falls 20% in a month. What do you do?",
        "What is your main goal?",
        "How much investing have you done before?",
        "How steady is your income or allowance?"
    };

    private static final String[][] OPTIONS = {
        { "Under 1 year", "1-2 years", "3-5 years", "6-10 years", "Over 10 years" },
        { "Sell everything", "Sell some", "Do nothing", "Buy a little more", "Buy a lot more" },
        { "Keep my money safe", "Earn a little more than savings", "Balance safety and growth",
          "Grow my money", "Grow it as fast as possible" },
        { "None", "Only savings accounts", "Unit trusts or ASB", "Some shares", "Many shares" },
        { "Very unsteady", "Unsteady", "Average", "Steady", "Very steady" }
    };

    public String[] questions() { return QUESTIONS; }

    public String[] options(int question) { return OPTIONS[question]; }

    /** answers[q] is the chosen option index 0-4, or -1 if unanswered. */
    public RiskProfile submit(Investor investor, int[] answers) throws InvalidInputException {
        if (answers == null || answers.length != QUESTIONS.length)
            throw new InvalidInputException("Answer all " + QUESTIONS.length + " questions.");
        int score = 0;
        for (int q = 0; q < answers.length; q++) {
            if (answers[q] < 0 || answers[q] >= OPTIONS[q].length)
                throw new InvalidInputException("Question " + (q + 1) + " has no answer.");
            score += answers[q] + 1;
        }
        RiskProfile profile = RiskProfile.fromScore(score);
        investor.setQuizScore(score);
        investor.setProfile(profile);
        return profile;
    }
}
