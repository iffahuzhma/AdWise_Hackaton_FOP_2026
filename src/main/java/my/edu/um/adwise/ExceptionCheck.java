package my.edu.um.adwise;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import my.edu.um.adwise.exception.*;
import my.edu.um.adwise.ai.LlmProfiler;
import my.edu.um.adwise.ai.ProfileAssessment;
import my.edu.um.adwise.io.LivePrices;
import my.edu.um.adwise.io.MarketRates;
import my.edu.um.adwise.model.profile.Aggressive;
import my.edu.um.adwise.model.profile.Conservative;
import my.edu.um.adwise.model.profile.Moderate;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.quant.OptimizerResult;
import my.edu.um.adwise.service.AuthService;

/**
 * Stand-alone check of the backend's error handling, through the same facade
 * the GUI uses. Each check feeds AdWiseApp a mistake a user could make and
 * expects the matching custom exception, so all 9 of them are proved to fire.
 * It also checks that money and holdings come back the same after a restart.
 *
 * It works on its own sample data in a temporary folder, so data/ is never
 * touched and the checks give the same result whatever data/ holds.
 *
 * Run it from the project folder:
 *   ./mvnw -q compile
 *   java -cp target/classes my.edu.um.adwise.ExceptionCheck
 * To check a computer that writes numbers with a comma (e.g. 9545,00), add
 *   -Duser.language=de -Duser.country=DE   after "java".
 * Owner: B
 */
public class ExceptionCheck {

    /** One step that should go wrong in a particular way. */
    interface Step {
        void run() throws Exception;
    }

    private static int passed = 0;
    private static int failed = 0;

    private static AdWiseApp app;
    private static Asset[] four;           // the four sample assets
    private static double[] goodWeights;   // the optimiser's mix for them

    public static void main(String[] args) throws Exception {
        Path dir = freshData();
        app = open(dir);

        System.out.println("=== AdWise ExceptionCheck ===");
        System.out.println("(data copy in " + dir + ")\n");

        // ---------------- 1. log in and register ----------------
        System.out.println("1. Log in and register");
        expect("wrong password", InvalidLoginException.class,
                () -> app.login("aisyah", "wrong!"));
        expect("unknown user", InvalidLoginException.class,
                () -> app.login("nobody", "pass123"));
        expect("username taken, different capitals", DuplicateUserException.class,
                () -> app.register("AISYAH", "secret1"));
        expect("blank username", InvalidInputException.class,
                () -> app.register("   ", "secret1"));
        expect("username with |", InvalidInputException.class,
                () -> app.register("a|b", "secret1"));
        expect("password too short", InvalidInputException.class,
                () -> app.register("farid", "123"));
        Investor farid = app.register("farid", "secret1");
        Investor mei = app.register("mei", "secret2");
        rule("new investors get unused ids (" + farid.getId() + ", " + mei.getId() + ")",
                !farid.getId().equals(mei.getId())
                        && !farid.getId().equals("u001") && !farid.getId().equals("u004")
                        && !mei.getId().equals("u001") && !mei.getId().equals("u004"));

        // ---------------- 2. the quiz ----------------
        System.out.println("\n2. Risk quiz");
        app.login("aisyah", "pass123");
        four = app.browseAssets();
        expect("propose before the quiz", RiskProfileNotSetException.class,
                () -> app.proposePortfolio(four, four.length));
        expect("a question left blank", InvalidInputException.class,
                () -> app.submitQuiz(new int[] { 2, 2, -1, 2, 2, 2, 2, 2, 2, 2, 2, 2 }));
        expect("only the old 5 answers", InvalidInputException.class,
                () -> app.submitQuiz(new int[] { 2, 2, 2, 2, 2 }));

        // likes risk (tolerance 30/30) but cannot afford it (capacity 6/30): the lower one wins
        app.submitQuiz(new int[] { 0, 0, 0, 0, 0, 0, 4, 4, 4, 4, 4, 4 });
        ProfileAssessment risky = app.lastAssessment();
        rule("can't afford risk but likes it -> Conservative (lower of the two)",
                risky.profile.level() == 0 && risky.source.contains("rule"));
        rule("warns about having no emergency fund", risky.warnings.contains("emergency fund"));
        rule("the AI may move at most one step from the rule: Aggressive vs rule Conservative -> Moderate",
                AdWiseApp.withinOneStep(new Aggressive(), new Conservative()).level() == 1
                && AdWiseApp.withinOneStep(new Conservative(), new Aggressive()).level() == 1
                && AdWiseApp.withinOneStep(new Moderate(), new Conservative()).level() == 1);
        ProfileAssessment parsed = LlmProfiler.parse("**PROFILE:** Moderate\nREASON: Steady income.\n"
                + "WARNINGS: None.\nSUITS: A balance.", "AI");
        rule("reads the AI's four-line reply", parsed.profile.level() == 1
                && parsed.reason.equals("Steady income.") && parsed.suits.equals("A balance."));
        expect("an AI reply with no valid profile is rejected", java.io.IOException.class,
                () -> LlmProfiler.parse("PROFILE: VERY BOLD\nREASON: x", "AI"));

        app.submitQuiz(new int[] { 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 });   // 18/30 each: Moderate
        rule("middle answers -> Moderate", ((Investor) app.currentUser()).getProfile().level() == 1);

        // ---------------- 3. the amount ----------------
        System.out.println("\n3. Amount typed in");
        expect("letters", InvalidAmountException.class, () -> app.parseAmount("abc"));
        expect("blank", InvalidAmountException.class, () -> app.parseAmount(""));
        expect("below the RM100 minimum", InvalidAmountException.class,
                () -> app.parseAmount("50"));
        expect("more than the cash", InvalidAmountException.class,
                () -> app.parseAmount("10000.01"));
        expect("NaN", InvalidAmountException.class, () -> app.parseAmount("NaN"));
        expect("Infinity", InvalidAmountException.class, () -> app.parseAmount("Infinity"));
        rule("\"  1000  \" is read as 1000", app.parseAmount("  1000  ") == 1000);

        // ---------------- 4. which assets ----------------
        System.out.println("\n4. Choosing assets");
        expect("only 2 assets", AllocationLimitException.class,
                () -> app.proposePortfolio(four, 2));
        expect("the same asset twice", AllocationLimitException.class,
                () -> app.proposePortfolio(new Asset[] { four[0], four[1], four[0] }, 3));
        OptimizerResult res = app.proposePortfolio(four, four.length);
        goodWeights = res.weights;
        rule("the optimiser finds a Moderate mix", res.volatility <= 0.12);

        // ---------------- 5. the weights ----------------
        System.out.println("\n5. Weights");
        expect("one weight above 40%", AllocationLimitException.class,
                () -> app.invest(four, new double[] { 0.5, 0.2, 0.2, 0.1 }, 4, 1000));
        expect("a negative weight", AllocationLimitException.class,
                () -> app.invest(four, new double[] { -0.1, 0.4, 0.4, 0.3 }, 4, 1000));
        expect("weights add up to 90%", AllocationLimitException.class,
                () -> app.invest(four, new double[] { 0.3, 0.2, 0.2, 0.2 }, 4, 1000));
        expect("missing weights", AllocationLimitException.class,
                () -> app.invest(four, new double[] { 0.4, 0.4 }, 4, 1000));
        expect("too much in shares and REITs", RiskLimitExceededException.class,
                () -> app.invest(four, equityHeavy(), 4, 1000));

        // ---------------- 6. admin: assets and prices ----------------
        System.out.println("\n6. Admin");
        app.login("admin", "admin123");
        expect("code already used", InvalidInputException.class,
                () -> app.addAsset("STOCK", "stk1", "Copy", "Utilities", true));
        expect("unknown type", InvalidInputException.class,
                () -> app.addAsset("GOLD", "GLD1", "Gold", "Metals", true));
        expect("blank name", InvalidInputException.class,
                () -> app.addAsset("STOCK", "NEW1", "  ", "Utilities", true));
        expect("code with : (breaks portfolios.txt)", InvalidInputException.class,
                () -> app.addAsset("STOCK", "A:B", "Colon Bhd", "Utilities", true));
        expect("code with a space", InvalidInputException.class,
                () -> app.addAsset("STOCK", "A B", "Space Bhd", "Utilities", true));
        expect("price for an unknown code", InvalidInputException.class,
                () -> app.addPrice("NOPE", "1.00"));
        expect("price of zero", InvalidInputException.class,
                () -> app.addPrice("STK1", "0"));
        expect("price in words", InvalidInputException.class,
                () -> app.addPrice("STK1", "one ringgit"));
        expect("switch off an unknown code", InvalidInputException.class,
                () -> app.setAssetActive("NOPE", false));

        // a non-compliant share with a full price history, and a new one with none
        app.addAsset("STOCK", "BANK1", "Sample Conventional Bank", "Finance", false);
        for (int i = 0; i < 13; i++) app.addPrice("BANK1", "" + (5 + 0.05 * i));
        app.addAsset("BOND", "NEWB", "Brand-new Sukuk", "Fixed income", true);

        // ---------------- 7. Shariah and price history ----------------
        System.out.println("\n7. Shariah-only and price history");
        app.login("aisyah", "pass123");
        app.setShariahOnly(false);
        Asset bank = find("BANK1");
        Asset fresh = find("NEWB");
        app.setShariahOnly(true);
        expect("non-compliant asset in Shariah-only mode", NonCompliantAssetException.class,
                () -> app.proposePortfolio(new Asset[] { four[2], four[3], bank }, 3));
        expect("asset with no price history", InsufficientDataException.class,
                () -> app.proposePortfolio(new Asset[] { four[2], four[3], fresh }, 3));
        app.login("admin", "admin123");
        app.setAssetActive("MMF1", false);
        app.login("aisyah", "pass123");
        expect("asset the admin switched off", InsufficientDataException.class,
                () -> app.proposePortfolio(four, four.length));
        app.login("admin", "admin123");
        app.setAssetActive("MMF1", true);

        // ---------------- 8. rebalance with nothing to rebalance ----------------
        System.out.println("\n8. Rebalance");
        app.login("mei", "secret2");
        rule("rebalance with no portfolio does nothing", app.rebalance() == null);

        // ---------------- 9. money survives a restart ----------------
        System.out.println("\n9. Invest, restart, compare");
        app.login("aisyah", "pass123");
        Portfolio p = app.invest(four, goodWeights, 4, 2500);
        double cash = ((Investor) app.currentUser()).getCash();
        double value = p.totalValue();
        rule("cash went down by exactly RM2,500", Math.abs(cash - 7500) < 0.005);
        double[] history = app.portfolioHistory(p);
        rule("the value chart ends at today's value (" + history.length + " months)",
                history.length == 13 && Math.abs(history[history.length - 1] - value) < 0.005);
        double[] stk = app.assetStats(four[0]);
        rule("12-month change = latest / price a year ago - 1",
                Math.abs(stk[2] - (four[0].getPrices().latest() / four[0].getPrices().get(0) - 1)) < 1e-12);

        app = open(dir);                       // a brand-new app reads the saved files
        app.login("aisyah", "pass123");
        Investor back = (Investor) app.currentUser();
        Portfolio again = app.myPortfolio();
        rule("aisyah is still there after a restart", back != null);
        rule("her cash is the same", Math.abs(back.getCash() - cash) < 0.005);
        rule("her portfolio is still there", again != null && again.count() == 4);
        rule("its value is the same", again != null && Math.abs(again.totalValue() - value) < 0.01);
        rule("her 1 transaction is still there", app.myTransactions().length == 1);
        rule("zara, farid and mei are still there", app.allInvestors().length == 4);

        // rebuilding sells the old portfolio first, so no money appears or vanishes
        app.invest(four, goodWeights, 4, 9000);
        double total = ((Investor) app.currentUser()).getCash() + app.myPortfolio().totalValue();
        rule("rebuilding keeps cash + portfolio the same", Math.abs(total - (cash + value)) < 0.01);

        // ---------------- 10. zakat ----------------
        System.out.println("\n10. Zakat estimate");
        rule("wealth below the RM38,748 nisab: none due", app.zakatDue() == 0);
        Files.writeString(dir.resolve("config.txt"),
                "LIVE_RATES=false\nLIVE_PRICES=false\nNISAB=5000\nNISAB_SOURCE=test figure\n");
        app = open(dir);                       // reads the new nisab from config.txt
        app.login("aisyah", "pass123");
        rule("nisab is read from config.txt", app.nisab() == 5000);
        rule("above the nisab: 2.5% of cash + portfolio",
                Math.abs(app.zakatDue() - 0.025 * app.myWealth()) < 0.005 && app.zakatDue() > 0);

        // ---------------- 11. BNM rates ----------------
        System.out.println("\n11. Bank Negara rates (offline: real replies saved as text)");
        String oprReply = "{\"data\":{\"year\":2026,\"date\":\"2026-11-05\",\"change_in_opr\":0,"
                + "\"new_opr_level\":2.75},\"meta\":{\"last_updated\":\"2026-11-10 00:44:02\"}}";
        String goldReply = "{\"data\":{\"effective_date\":\"2026-12-04\",\"one_oz\":{\"buying\":15882,"
                + "\"selling\":16545},\"half_oz\":{\"buying\":7941,\"selling\":8428}}}";
        rule("reads the OPR, 2.75", MarketRates.numberAfter(oprReply, "\"new_opr_level\":") == 2.75);
        rule("reads the date it was set", MarketRates.textAfter(oprReply, "\"date\":\"").equals("2026-11-05"));
        String oneOunce = goldReply.substring(goldReply.indexOf("\"one_oz\""));
        rule("reads the 1 oz buying price, 15882 (not selling, not half oz)",
                MarketRates.numberAfter(oneOunce, "\"buying\":") == 15882);
        rule("no internet, no rates.txt: falls back to config.txt",
                app.oprFrom().equals("config") && app.riskFreeRate() == 0.03);

        Files.writeString(dir.resolve("rates.txt"), "OPR|2.75|2026-11-05\nGOLD|15882|2026-12-04\n");
        app = open(dir);
        app.login("aisyah", "pass123");
        double nisab = 15882 / MarketRates.GRAMS_PER_OUNCE * 85;
        rule("no internet: uses the saved rates.txt", app.oprFrom().equals("saved")
                && app.goldFrom().equals("saved"));
        rule("risk-free return is the OPR, 0.0275", Math.abs(app.riskFreeRate() - 0.0275) < 1e-12);
        rule("nisab is 85 g of gold: RM" + Math.round(nisab), Math.abs(app.nisab() - nisab) < 0.005);
        rule("the screen says it is a saved copy", app.nisabSource().contains("saved copy"));

        // ---------------- 12. Ask AdWise ----------------
        System.out.println("\n12. Ask AdWise (no ILMU key here, so the rules answer)");
        expect("blank question", InvalidInputException.class, () -> app.ask("   "));
        expect("question over 300 characters", InvalidInputException.class,
                () -> app.ask("x".repeat(AdWiseApp.MAX_QUESTION + 1)));
        rule("refuses a buy tip", app.ask("Should I buy more STK1?").contains("can't tell you to buy"));
        rule("refuses a tip in Malay", app.ask("Patut saya beli saham ni?").contains("can't tell you to buy"));
        rule("zakat answer uses her figures and the nisab",
                app.ask("Do I need to pay zakat?").contains(String.format("RM%,.2f", app.nisab())));
        rule("'what about the REITs?' finds her REIT holding",
                app.ask("what about the REITs?").startsWith("Sample Islamic REIT is"));
        rule("'multiple ... property' does not trip 'tip' or 'opr'",
                app.ask("I have multiple questions about property").startsWith("I'm the offline helper"));
        rule("each question and answer is kept (" + app.chatHistory().length / 2 + " so far)",
                app.chatHistory().length == 10 && app.chatLabel(1).contains("rules"));
        app.logout();
        app.login("aisyah", "pass123");
        rule("logging in again starts a fresh conversation", app.chatHistory().length == 0);

        // ---------------- 13. live prices ----------------
        System.out.println("\n13. Live prices (offline: a real Yahoo reply saved as text)");
        double[] q = LivePrices.parseYahoo("{\"chart\":{\"result\":[{\"meta\":{\"currency\":\"MYR\","
                + "\"symbol\":\"5347.KL\",\"regularMarketTime\":1796374598,\"gmtoffset\":28800,"
                + "\"regularMarketPrice\":12.9,\"regularMarketChangePercent\":-0.922}}]}}");
        rule("reads the price (12.9) and its time from a Yahoo reply", q[0] == 12.9 && q[1] == 1796374598);
        Asset utility = find("STK1");
        rule("with no live price, the current price is the last monthly close",
                !utility.hasLivePrice() && utility.currentPrice() == utility.getPrices().latest()
                && utility.priceNote().endsWith("close"));

        Files.writeString(dir.resolve("live.txt"), "STK1|12.00|4 Dec 2026, 16:56\n");
        app = open(dir);                                  // offline: reads the saved live.txt
        app.login("aisyah", "pass123");
        utility = find("STK1");
        rule("offline, it uses the price saved in live.txt (RM12.00) and says so",
                utility.currentPrice() == 12.00 && utility.priceNote().contains("saved") && utility.priceNote().contains("offline"));
        rule("the returns and volatility still come from the monthly prices",
                utility.getPrices().latest() == 11.60);
        Portfolio bought = app.invest(four, goodWeights, 4, 1000);
        rule("bought at today's price, it is worth what was paid (RM1,000.00)",
                Math.abs(bought.totalValue() - 1000) < 0.005);

        summary();
    }

    // ---------------- helpers ----------------

    /** Runs a step and passes only if it throws exactly the expected exception. */
    private static void expect(String what, Class<? extends Exception> wanted, Step step) {
        String got;
        try {
            step.run();
            got = "no error";
        } catch (Exception e) {
            if (wanted.isInstance(e)) {
                System.out.printf("   PASS  %-42s %s: %s%n", what,
                        wanted.getSimpleName(), e.getMessage());
                passed++;
                return;
            }
            got = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        System.out.printf("   FAIL  %-42s wanted %s, got %s%n", what, wanted.getSimpleName(), got);
        failed++;
    }

    private static void rule(String what, boolean ok) {
        System.out.printf("   %s  %s%n", ok ? "PASS" : "FAIL", what);
        if (ok) passed++; else failed++;
    }

    private static void summary() {
        System.out.println("\n" + passed + " passed, " + failed + " failed"
                + (failed == 0 ? ": every mistake is caught by the right exception." : "."));
    }

    /** 40% share, 40% REIT, 20% sukuk: 80% equity, above Moderate's 60%. */
    private static double[] equityHeavy() {
        double[] w = new double[four.length];
        for (int i = 0; i < four.length; i++) {
            String id = four[i].getId();
            if (id.equals("STK1") || id.equals("REIT1")) w[i] = 0.4;
            else if (id.equals("SUK1")) w[i] = 0.2;
        }
        return w;
    }

    private static Asset find(String id) {
        Asset[] all = app.browseAssets();
        for (int i = 0; i < all.length; i++) if (all[i].getId().equals(id)) return all[i];
        throw new IllegalStateException("asset " + id + " not found");
    }

    private static AdWiseApp open(Path dir) {
        AdWiseApp a = new AdWiseApp(dir.toString());
        a.start();
        return a;
    }

    /**
     * A temporary data folder: the sample assets and prices from data/, the admin,
     * two investors with a gap between their ids, and no portfolios or transactions yet.
     */
    private static Path freshData() throws IOException {
        Path dir = Files.createTempDirectory("adwise-check");
        // four fixed sample assets, so these checks do not change when data/ gets real prices
        Files.writeString(dir.resolve("assets.txt"),
                "STOCK|STK1|Sample Utilities Bhd|Utilities|COMPLIANT|ACTIVE\n"
                + "REIT|REIT1|Sample Islamic REIT|Property|COMPLIANT|ACTIVE\n"
                + "BOND|SUK1|Sample Sukuk Fund|Fixed income|COMPLIANT|ACTIVE\n"
                + "MMF|MMF1|Sample Islamic Money Market Fund|Cash|COMPLIANT|ACTIVE\n");
        Files.writeString(dir.resolve("prices.txt"),
                "STK1|2025-11|10.00|10.20|10.05|10.40|10.65|10.30|10.80|11.05|10.90|11.20|11.45|11.10|11.60\n"
                + "REIT1|2025-11|1.50|1.52|1.49|1.55|1.57|1.54|1.58|1.61|1.60|1.63|1.62|1.66|1.68\n"
                + "SUK1|2025-11|1.000|1.003|1.006|1.004|1.009|1.012|1.014|1.013|1.018|1.021|1.023|1.026|1.029\n"
                + "MMF1|2025-11|1.0000|1.0025|1.0050|1.0075|1.0100|1.0125|1.0150|1.0175|1.0200|1.0225|1.0250"
                + "|1.0275|1.0300\n");
        try (PrintWriter out = new PrintWriter(dir.resolve("users.txt").toFile())) {
            out.println("ADMIN|a001|admin|" + AuthService.hash("admin123") + "|-|-|-|-");
            out.println("INV|u001|aisyah|" + AuthService.hash("pass123") + "|-|true|0|10000.00");
            // u002 and u003 are missing on purpose: new ids must still not repeat u004
            out.println("INV|u004|zara|" + AuthService.hash("pass456") + "|-|true|0|10000.00");
        }
        Files.writeString(dir.resolve("portfolios.txt"), "");
        Files.writeString(dir.resolve("config.txt"), "LIVE_RATES=false\nLIVE_PRICES=false\n");   // never go online here
        Files.writeString(dir.resolve("transactions.txt"), "");
        return dir;
    }
}
