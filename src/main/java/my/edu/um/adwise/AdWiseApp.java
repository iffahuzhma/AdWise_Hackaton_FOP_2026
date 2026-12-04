package my.edu.um.adwise;

import java.io.IOException;
import java.time.LocalDate;

import my.edu.um.adwise.ai.Explainer;
import my.edu.um.adwise.ai.LlmExplainer;
import my.edu.um.adwise.ai.RuleBasedExplainer;
import my.edu.um.adwise.exception.*;
import my.edu.um.adwise.io.Config;
import my.edu.um.adwise.io.FileManager;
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

    private final LlmExplainer llm;
    private final Explainer rules = new RuleBasedExplainer();
    private String lastExplainerLabel = "";

    private final MarketRates rates;
    private final double riskFree;
    private User current;

    public AdWiseApp(String dataDir) {
        Config config = new Config(dataDir + "/config.txt");
        files = new FileManager(dataDir);
        rates = MarketRates.load(dataDir, config);     // BNM live, else saved, else config
        riskFree = rates.riskFree();
        portfolioService = new PortfolioService(new Optimizer(
                config.getInt("SIMULATIONS", 20000),
                riskFree,
                config.getInt("SEED", 42)));
        zakatService = new ZakatService(rates.nisab(), rates.nisabLabel());
        llm = new LlmExplainer(config.get("LLM_API_URL", ""),
                config.get("LLM_API_KEY", ""), config.get("LLM_MODEL", ""));
    }

    /** Loads every data file. Call once at start-up. */
    public void start() {
        files.loadAll(users, assets, portfolios, transactions);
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
        return current;
    }

    public void logout() { current = null; }

    public User currentUser() { return current; }

    // ---------------- quiz and settings ----------------

    public String[] quizQuestions() { return quiz.questions(); }

    public String[] quizOptions(int question) { return quiz.options(question); }

    public RiskProfile submitQuiz(int[] answers) throws InvalidInputException {
        RiskProfile p = quiz.submit(investor(), answers);
        files.saveUsers(users);
        return p;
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
