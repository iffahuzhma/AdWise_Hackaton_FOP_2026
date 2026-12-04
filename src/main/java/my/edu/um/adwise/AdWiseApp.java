package my.edu.um.adwise;

import java.io.IOException;
import java.time.LocalDate;

import my.edu.um.adwise.ai.Advisor;
import my.edu.um.adwise.ai.AdvisorFacts;
import my.edu.um.adwise.ai.Explainer;
import my.edu.um.adwise.ai.IlmuClient;
import my.edu.um.adwise.ai.LlmAdvisor;
import my.edu.um.adwise.ai.LlmProfiler;
import my.edu.um.adwise.ai.ProfileAssessment;
import my.edu.um.adwise.ai.Profiler;
import my.edu.um.adwise.ai.RuleBasedProfiler;
import my.edu.um.adwise.ai.LlmExplainer;
import my.edu.um.adwise.ai.RuleBasedAdvisor;
import my.edu.um.adwise.ai.RuleBasedExplainer;
import my.edu.um.adwise.exception.*;
import my.edu.um.adwise.io.Config;
import my.edu.um.adwise.io.FileManager;
import my.edu.um.adwise.io.LivePrices;
import my.edu.um.adwise.io.MarketRates;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.portfolio.Transaction;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.User;
import my.edu.um.adwise.quant.Optimizer;
import my.edu.um.adwise.quant.OptimizerResult;
import my.edu.um.adwise.quant.Stats;
import my.edu.um.adwise.service.*;
import my.edu.um.adwise.store.*;

/**
 * The facade: the ONLY backend class the GUI imports (plus the model classes it returns).
 * Every screen calls these methods; custom exceptions travel up to the screen,
 * which catches AdWiseException and shows the message.
 *
 * Freeze these method signatures on day 1. A builds screens against them while
 * B, C and D fill in the services behind them.
 * Owner: B
 */
public class AdWiseApp {
    public static final String DISCLAIMER = "Educational simulator. Not financial advice.";

    private final FileManager files;
    private final UserStore users = new UserStore();
    private final AssetStore assets = new AssetStore();
    private final PortfolioStore portfolios = new PortfolioStore();
    private final TransactionStore transactions = new TransactionStore();

    private final AuthService auth = new AuthService(users);
    private final QuizService quiz = new QuizService();
    private final PortfolioService portfolioService;
    private final RebalanceService rebalanceService = new RebalanceService();
    private final AdminService adminService = new AdminService(assets);
    private final ZakatService zakatService;

    private final IlmuClient ilmu;
    private final LlmExplainer llm;
    private final Explainer rules = new RuleBasedExplainer();
    private final Advisor aiAdvisor;
    private final Profiler aiProfiler;
    private final RuleBasedProfiler ruleProfiler = new RuleBasedProfiler();   // never throws
    private ProfileAssessment lastAssessment;
    private final RuleBasedAdvisor ruleAdvisor = new RuleBasedAdvisor();   // never throws

    // the Ask AdWise conversation: question, answer, question, answer, ...
    public static final int MAX_QUESTION = 300;
    private String[] chat = new String[40];
    private String[] chatLabels = new String[40];    // who wrote each answer
    private int chatCount = 0;
    private String lastExplainerLabel = "";

    private final MarketRates rates;
    private final LivePrices livePrices;
    private final boolean livePricesOn;
    private final double riskFree;
    private User current;

    public AdWiseApp(String dataDir) {
        Config config = new Config(dataDir + "/config.txt");
        files = new FileManager(dataDir);
        rates = MarketRates.load(dataDir, config);     // BNM live, else saved, else config
        livePrices = new LivePrices(dataDir);
        livePricesOn = !config.get("LIVE_PRICES", "true").equalsIgnoreCase("false");
        riskFree = rates.riskFree();
        portfolioService = new PortfolioService(new Optimizer(
                config.getInt("SIMULATIONS", 20000),
                riskFree,
                config.getInt("SEED", 42)));
        zakatService = new ZakatService(rates.nisab(), rates.nisabLabel());
        ilmu = new IlmuClient(config.get("LLM_API_URL", ""),
                config.get("LLM_API_KEY", ""), config.get("LLM_MODEL", ""));
        llm = new LlmExplainer(ilmu);
        aiAdvisor = new LlmAdvisor(ilmu);
        aiProfiler = new LlmProfiler(ilmu);
    }

    /** Loads every data file. Call once at start-up. */
    public void start() {
        files.loadAll(users, assets, portfolios, transactions);
        livePrices.loadSaved(assets);                  // yesterday's prices if we are offline
        if (livePricesOn) livePrices.refresh(assets);  // today's, if the internet answers in time
    }

    // ---------------- live prices ----------------

    /** Fetches today's prices again. Returns how many came in. Takes up to a few seconds. */
    public int refreshPrices() {
        return livePrices.refresh(assets);
    }

    /** One line for the screen, e.g. "Live prices for 13 of 13 assets. From ..." */
    public String priceStatus() {
        int live = 0, saved = 0, total = 0;
        for (int i = 0; i < assets.count(); i++) {
            Asset a = assets.get(i);
            if (!a.isActive()) continue;
            total++;
            if (a.hasLivePrice() && a.isLivePriceSaved()) saved++;
            else if (a.hasLivePrice()) live++;
        }
        if (live > 0)
            return "Live prices for " + live + " of " + total + " assets, each with its time. "
                    + "From Yahoo Finance (unofficial) and Bank Negara Malaysia.";
        if (saved > 0)
            return "Offline: showing the prices saved at the last refresh"
                    + (saved < total ? " (" + saved + " of " + total + " assets; the rest use their monthly close)." : ".");
        return "Offline: showing each asset's last monthly close.";
    }

    // ---------------- login ----------------

    public Investor register(String username, String password)
            throws DuplicateUserException, InvalidInputException {
        Investor inv = auth.register(username, password);
        files.saveUsers(users);
        current = inv;
        return inv;
    }

    public User login(String username, String password) throws InvalidLoginException {
        current = auth.login(username, password);
        chatCount = 0;                       // each user starts a fresh conversation
        lastAssessment = null;
        return current;
    }

    public void logout() {
        current = null;
        chatCount = 0;
        lastAssessment = null;
    }

    public User currentUser() { return current; }

    // ---------------- quiz and settings ----------------

    public String[] quizQuestions() { return quiz.questions(); }

    public String[] quizOptions(int question) { return quiz.options(question); }

    /**
     * Sets the investor's risk profile from the 12 answers. The ILMU AI reads them
     * and decides; the scoring rule checks it, and if the AI's choice is more than
     * one step from the rule's (Conservative vs Aggressive), it is moved one step
     * back towards the rule. With no AI, the rule decides. The details are kept
     * for lastAssessment(). May take a second or two: call it off the screen's thread.
     */
    public RiskProfile submitQuiz(int[] answers) throws InvalidInputException {
        Investor inv = investor();
        RiskProfile rule = quiz.submit(inv, answers);       // checks answers, saves the score
        int capacity = QuizService.capacityScore(answers);
        int tolerance = QuizService.toleranceScore(answers);

        ProfileAssessment a;
        try {
            a = aiProfiler.assess(quiz.questions(), quiz.chosen(answers), answers,
                    capacity, tolerance, rule.level());
            RiskProfile asked = a.profile;
            a.profile = withinOneStep(asked, rule);          // the guardrail
            if (a.profile.level() != asked.level()) {
                a.note = "The AI chose " + titleCase(asked.name()) + ", but AdWise's scoring rule gives "
                        + titleCase(rule.name()) + ", so AdWise moved it one step to "
                        + titleCase(a.profile.name()) + ".";
            }
        } catch (IOException e) {
            a = ruleProfiler.assess(quiz.questions(), quiz.chosen(answers), answers,
                    capacity, tolerance, rule.level());
        }
        a.ruleCheck = "Scoring rule: risk capacity " + capacity + "/30, risk tolerance " + tolerance
                + "/30, giving " + titleCase(rule.name()) + ".";
        inv.setProfile(a.profile);
        lastAssessment = a;
        files.saveUsers(users);
        return a.profile;
    }

    /** The AI's profile, moved back to one step from the rule's if it is further away. */
    public static RiskProfile withinOneStep(RiskProfile ai, RiskProfile rule) {
        int gap = ai.level() - rule.level();
        if (gap > 1) return RiskProfile.fromLevel(rule.level() + 1);
        if (gap < -1) return RiskProfile.fromLevel(rule.level() - 1);
        return ai;
    }

    /** The assessment from the last quiz taken in this session, or null. */
    public ProfileAssessment lastAssessment() { return lastAssessment; }

    private static String titleCase(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    public void setShariahOnly(boolean on) {
        investor().setShariahOnly(on);
        files.saveUsers(users);
    }

    // ---------------- browse and build ----------------

    /** Active assets; in Shariah-only mode, compliant ones only. */
    public Asset[] browseAssets() {
        Investor inv = investor();
        int n = 0;
        Asset[] out = new Asset[assets.count()];
        for (int i = 0; i < assets.count(); i++) {
            Asset a = assets.get(i);
            if (!a.isActive()) continue;
            if (inv.isShariahOnly() && !a.isShariahCompliant()) continue;
            out[n++] = a;
        }
        Asset[] trimmed = new Asset[n];
        for (int i = 0; i < n; i++) trimmed[i] = out[i];
        return trimmed;
    }

    public double parseAmount(String text) throws InvalidAmountException {
        Investor inv = investor();
        return portfolioService.parseAmount(inv, portfolios.findByOwner(inv.getId()), text);
    }

    public OptimizerResult proposePortfolio(Asset[] chosen, int n)
            throws RiskProfileNotSetException, NonCompliantAssetException, InsufficientDataException,
                   AllocationLimitException, RiskLimitExceededException {
        return portfolioService.propose(investor(), chosen, n);
    }

    /**
     * Buys a new portfolio. If the investor already has one, it is sold back into
     * cash first, so no money is lost.
     */
    public Portfolio invest(Asset[] chosen, double[] weights, int n, double amount)
            throws RiskProfileNotSetException, NonCompliantAssetException, InsufficientDataException,
                   AllocationLimitException, RiskLimitExceededException, InvalidAmountException {
        Investor inv = investor();
        String today = LocalDate.now().toString();
        Portfolio existing = portfolios.findByOwner(inv.getId());
        Portfolio p = portfolioService.invest(inv, existing, chosen, weights, n, amount, today);
        portfolios.put(p);
        transactions.add(new Transaction(transactions.nextId(), inv.getId(), today,
                "INVEST", amount, (existing == null ? "" : "rebuilt, ") + n + " holdings"));
        saveAfterTrade();
        return p;
    }

    public Portfolio myPortfolio() {
        return portfolios.findByOwner(investor().getId());
    }

    /**
     * {expected return, volatility, Sharpe ratio} of a portfolio at its current
     * weights, all yearly. Sharpe is 0 when volatility is 0.
     */
    public double[] portfolioStats(Portfolio p) {
        int n = p.count();
        Asset[] held = new Asset[n];
        double[] w = new double[n];
        for (int i = 0; i < n; i++) {
            held[i] = p.get(i).getAsset();
            w[i] = p.currentWeight(i);
        }
        double ret = Stats.portfolioReturn(w, Stats.annualMeans(held, n), n);
        double vol = Stats.portfolioVolatility(w, Stats.annualCovariance(held, n), n);
        double sharpe = vol > 0 ? (ret - riskFree) / vol : 0;
        return new double[] { ret, vol, sharpe };
    }

    /** Value of today's holdings at each past month's prices, oldest first. */
    public double[] portfolioHistory(Portfolio p) { return portfolioService.history(p); }

    /**
     * {yearly return, yearly volatility, change over the last 12 months} of one
     * asset. The 12-month change is NaN if it has fewer than 13 prices.
     */
    public double[] assetStats(Asset a) {
        Asset[] one = { a };
        double ret = Stats.annualMeans(one, 1)[0];
        double vol = Math.sqrt(Stats.annualCovariance(one, 1)[0][0]);
        PriceSeries prices = a.getPrices();
        double change = Double.NaN;
        if (prices.count() >= 13)
            change = prices.latest() / prices.get(prices.count() - 13) - 1;
        return new double[] { ret, vol, change };
    }

    // ---------------- AI explainer ----------------

    /** Tries the LLM, falls back to rules on any failure. Never throws. */
    public String[] explain(Portfolio p) {
        RiskProfile profile = investor().getProfile();
        try {
            String[] lines = llm.explain(p, profile);
            lastExplainerLabel = llm.sourceLabel();
            return lines;
        } catch (IOException e) {
            lastExplainerLabel = rules.sourceLabel();
            try {
                return rules.explain(p, profile);
            } catch (IOException never) {
                return new String[p.count()];
            }
        }
    }

    public String lastExplainerLabel() { return lastExplainerLabel; }

    // ---------------- rebalance and history ----------------

    public double[] drift(Portfolio p) { return rebalanceService.findDrift(p); }

    public boolean needsRebalance(Portfolio p) { return rebalanceService.needsRebalance(p); }

    public Portfolio rebalance() {
        Portfolio p = myPortfolio();
        if (p == null) return null;
        String today = LocalDate.now().toString();
        rebalanceService.rebalance(p, today);
        transactions.add(new Transaction(transactions.nextId(), p.getOwnerId(), today,
                "REBALANCE", p.totalValue(), "back to target weights"));
        saveAfterTrade();
        return p;
    }

    /** Units each holding would buy (+) or sell (-) if the investor rebalanced now. */
    public double[] rebalancePreview(Portfolio p) { return rebalanceService.previewTrades(p); }

    public Transaction[] myTransactions() {
        return transactions.forUser(investor().getId());
    }

    // ---------------- Ask AdWise ----------------

    /**
     * Answers a question about the investor's own portfolio or Islamic finance.
     * Tries the ILMU AI with the last 2 questions and answers for context, and
     * falls back to the rule-based advisor on any failure. Never throws for
     * network problems; only a blank or too-long question is refused.
     */
    public String ask(String question) throws InvalidInputException {
        question = question == null ? "" : question.trim();
        if (question.isEmpty()) throw new InvalidInputException("Type a question first.");
        if (question.length() > MAX_QUESTION)
            throw new InvalidInputException("Keep your question under " + MAX_QUESTION + " characters.");

        // the last 2 questions and answers, then the new question
        int from = Math.max(0, chatCount - 4);
        int n = chatCount - from + 1;
        String[] turns = new String[n];
        for (int i = 0; i < n - 1; i++) turns[i] = chat[from + i];
        turns[n - 1] = question;

        AdvisorFacts facts = advisorFacts();
        String answer;
        String label;
        try {
            answer = aiAdvisor.answer(facts, turns, n);
            label = aiAdvisor.sourceLabel();
        } catch (IOException e) {
            answer = ruleAdvisor.answer(facts, turns, n);   // RuleBasedAdvisor never throws
            label = ruleAdvisor.sourceLabel();
        }

        if (chatCount + 2 > chat.length) {                  // full: drop the oldest question and answer
            for (int i = 2; i < chatCount; i++) {
                chat[i - 2] = chat[i];
                chatLabels[i - 2] = chatLabels[i];
            }
            chatCount -= 2;
        }
        chat[chatCount] = question;
        chatLabels[chatCount] = "";
        chat[chatCount + 1] = answer;
        chatLabels[chatCount + 1] = label;
        chatCount += 2;
        return answer;
    }

    /** The conversation so far: even indexes are questions, odd ones answers. */
    public String[] chatHistory() {
        String[] out = new String[chatCount];
        for (int i = 0; i < chatCount; i++) out[i] = chat[i];
        return out;
    }

    /** Who wrote answer i of chatHistory(), e.g. "Answered by AI (ILMU ...)". */
    public String chatLabel(int i) { return chatLabels[i]; }

    /** True if an ILMU key is set, so answers may come from the AI. */
    public boolean aiConfigured() { return ilmu.isConfigured(); }

    /** Everything the advisors may say about the logged-in investor. */
    private AdvisorFacts advisorFacts() {
        Investor inv = investor();
        Portfolio p = myPortfolio();
        AdvisorFacts f = new AdvisorFacts();
        f.username = inv.getUsername();
        f.profile = inv.getProfile();
        f.shariahOnly = inv.isShariahOnly();
        f.cash = inv.getCash();
        f.portfolio = p;
        if (p != null) {
            f.stats = portfolioStats(p);
            f.drift = drift(p);
            f.trades = rebalancePreview(p);
            f.needsRebalance = needsRebalance(p);
        }
        f.wealth = myWealth();
        f.nisab = nisab();
        f.nisabSource = nisabSource();
        f.zakatDue = zakatDue();
        f.riskFree = riskFree;
        f.riskFreeSource = rates.riskFreeLabel();
        f.available = browseAssets();
        f.assessment = lastAssessment;
        return f;
    }

    // ---------------- zakat ----------------

    /** The investor's wealth in AdWise: cash plus what their portfolio is worth now. */
    public double myWealth() {
        Portfolio p = myPortfolio();
        return investor().getCash() + (p == null ? 0 : p.totalValue());
    }

    public double zakatDue() { return zakatService.due(myWealth()); }

    public double nisab() { return zakatService.getNisab(); }

    public String nisabSource() { return zakatService.getSource(); }

    // ---------------- market rates ----------------

    /** The risk-free return used in every Sharpe ratio, as a fraction. */
    public double riskFreeRate() { return riskFree; }

    /** Where it came from, e.g. "BNM's OPR of 2.75% (set 2026-11-05)". */
    public String riskFreeSource() { return rates.riskFreeLabel(); }

    /** Where each rate came from: "live", "saved" or "config". */
    public String oprFrom() { return rates.oprFrom(); }
    public String goldFrom() { return rates.goldFrom(); }

    // ---------------- admin ----------------

    public Asset[] allAssets() { return assets.toArray(); }

    public Asset addAsset(String type, String id, String name, String sector, boolean compliant)
            throws InvalidInputException {
        Asset a = adminService.addAsset(type, id, name, sector, compliant);
        files.saveAssets(assets);
        files.savePrices(assets);
        return a;
    }

    public void setAssetActive(String id, boolean active) throws InvalidInputException {
        adminService.setActive(id, active);
        files.saveAssets(assets);
    }

    public void addPrice(String id, String priceText) throws InvalidInputException {
        adminService.addPrice(id, priceText);
        files.savePrices(assets);
    }

    public Investor[] allInvestors() {
        int n = 0;
        for (int i = 0; i < users.count(); i++) if (users.get(i) instanceof Investor) n++;
        Investor[] out = new Investor[n];
        int k = 0;
        for (int i = 0; i < users.count(); i++)
            if (users.get(i) instanceof Investor inv) out[k++] = inv;
        return out;
    }

    // ---------------- helpers ----------------

    private Investor investor() {
        if (current instanceof Investor inv) return inv;
        throw new IllegalStateException("This action needs a logged-in investor.");
    }

    private void saveAfterTrade() {
        files.saveUsers(users);              // cash changed
        files.savePortfolios(portfolios);
        files.saveTransactions(transactions);
    }
}
