package my.edu.um.adwise.model.user;

import my.edu.um.adwise.io.FileFormat;
import my.edu.um.adwise.model.profile.RiskProfile;

/** A student who takes the quiz, builds and tracks a portfolio. Owner: B */
public class Investor extends User {
    public static final double STARTING_CASH = 10000.00;

    private RiskProfile profile;      // null until the quiz is taken
    private boolean shariahOnly;
    private int quizScore;
    private double cash;

    public Investor(String id, String username, String passwordHash,
                    RiskProfile profile, boolean shariahOnly, int quizScore, double cash) {
        super(id, username, passwordHash);
        this.profile = profile;
        this.shariahOnly = shariahOnly;
        this.quizScore = quizScore;
        this.cash = cash;
    }

    @Override
    public Screen[] getMenu() {
        return new Screen[] { Screen.DASHBOARD, Screen.QUIZ, Screen.BROWSE, Screen.BUILD,
                              Screen.PORTFOLIO, Screen.REBALANCE, Screen.TRANSACTIONS, Screen.ASK };
    }

    @Override
    public boolean canAccess(Screen screen) {
        return screen != Screen.ASSET_MANAGER && screen != Screen.INVESTORS;
    }

    @Override
    public String toFileLine() {
        String p = (profile == null) ? "-" : profile.name();
        return "INV|" + id + "|" + username + "|" + passwordHash + "|" + p + "|"
                + shariahOnly + "|" + quizScore + "|" + FileFormat.money(cash);
    }

    public RiskProfile getProfile() { return profile; }
    public void setProfile(RiskProfile profile) { this.profile = profile; }
    public boolean isShariahOnly() { return shariahOnly; }
    public void setShariahOnly(boolean shariahOnly) { this.shariahOnly = shariahOnly; }
    public int getQuizScore() { return quizScore; }
    public void setQuizScore(int quizScore) { this.quizScore = quizScore; }
    public double getCash() { return cash; }
    public void setCash(double cash) { this.cash = cash; }
}
