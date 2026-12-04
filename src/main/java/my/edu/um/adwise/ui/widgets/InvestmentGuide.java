package my.edu.um.adwise.ui.widgets;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import my.edu.um.adwise.AdWiseApp;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.service.RebalanceService;
import my.edu.um.adwise.ui.FxApp;

/**
 * A pop-up window with seven tabs. Four explain the kinds of investment in
 * AdWise (shares, Islamic REITs, sukuk funds, money market): what each is, how
 * it earns, what makes it Shariah-compliant, and how risky it has been in
 * AdWise's own price data. Three explain the ideas AdWise uses to judge a
 * portfolio (volatility, the Sharpe ratio, rebalancing) with the investor's
 * own figures. The figures count up each time a tab is opened.
 * Owner: A
 */
public class InvestmentGuide {

    // the first four topics are asset types (as in typeCode()), the last three are ideas
    private static final String[] TYPES = { "STOCK", "REIT", "BOND", "MMF", "VOLATILITY", "SHARPE", "REBALANCE" };
    private static final String[] TITLES = { "Shares", "Islamic REITs", "Sukuk funds", "Money market",
                                              "Volatility", "Sharpe ratio", "Rebalancing" };
    private static final int ASSET_TYPES = 4;
    private static final String[] ONE_LINE = {
        "Own a small part of a company.",
        "Own a share of buildings that earn rent.",
        "Islamic bonds: a share of real assets that pay profit, not interest.",
        "Short-term Islamic deposits: the steadiest place to keep money."
    };
    private static final String[] HOW_IT_EARNS = {
        "You earn when the company's share price rises and from the dividends it pays out of its "
            + "profits. Prices can rise or fall a lot in a year.",
        "A REIT owns property such as malls, offices, warehouses or hospitals and pays most of the "
            + "rent to its investors, so it gives a steady income. Its price moves with the property "
            + "market and with profit rates.",
        "Sukuk holders own a share of a real asset or project and receive part of the profit or rent "
            + "it earns. A sukuk fund holds many of them, so its price moves gently. AdWise's two sukuk "
            + "funds are global and priced in US dollars, so the ringgit exchange rate moves them too.",
        "The money goes into very short-term Islamic deposits and papers. It earns about the overnight "
            + "Islamic interbank rate set by the market around Bank Negara's OPR, and its value almost "
            + "never falls. AdWise's money market is an index built from Bank Negara's daily rates."
    };
    private static final String[] SHARIAH = {
        "The Securities Commission's Shariah Advisory Council screens every Bursa share twice a year: "
            + "what the company does (limits on income from things like conventional banking, alcohol "
            + "and gambling) and its finances (cash and debt each under a third of its assets). Only "
            + "shares on its list are Shariah-compliant.",
        "An Islamic REIT follows the SC's guidelines for Islamic REITs: its rent from tenants whose "
            + "business is not Shariah-compliant must stay small, and its financing must be Islamic. "
            + "The SC marks Shariah REITs on its list.",
        "Sukuk are built to avoid riba (interest): the return comes from owning or leasing a real "
            + "asset. Each sukuk fund is supervised by its own Shariah board.",
        "Islamic money market funds use Islamic deposits and instruments only, so the return is profit "
            + "from Shariah contracts, not interest."
    };
    private static final String[] GOOD_FOR = {
        "Growth over many years, if you can live with big swings. Your risk profile caps how much of "
            + "your portfolio can be in shares and REITs.",
        "Regular income and spreading risk beyond shares. AdWise counts REITs with shares in the "
            + "shares-and-REITs limit.",
        "Steadying a portfolio: they swing far less than shares, so they let a careful investor own "
            + "some growth.",
        "Money you may need soon, and keeping a careful portfolio steady. It earns little but almost "
            + "never loses."
    };
    private static final String[] RISK_WORDS = { "High", "Medium", "Low", "Very low" };

    /** Opens the guide over the owner window, on the tab for the given type (or the first). */
    public static void show(Window owner, AdWiseApp app, String startType) {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        Tab[] all = new Tab[TYPES.length];
        for (int i = 0; i < TYPES.length; i++) {
            final int k = i;
            all[k] = new Tab(TITLES[k]);
            // build the tab each time it is opened, so its numbers count up again
            all[k].setOnSelectionChanged(e -> {
                if (all[k].isSelected()) all[k].setContent(page(app, k));
            });
            tabs.getTabs().add(all[k]);
        }
        int start = 0;
        for (int i = 0; i < TYPES.length; i++) if (TYPES[i].equals(startType)) start = i;
        all[start].setContent(page(app, start));
        tabs.getSelectionModel().select(start);

        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("AdWise · Investment guide");
        Button close = new Button("Close");
        close.getStyleClass().add("primary");
        close.setOnAction(e -> stage.close());
        HBox bottom = new HBox(close);
        bottom.setAlignment(Pos.CENTER_RIGHT);
        bottom.setPadding(new Insets(10, 16, 14, 16));
        VBox root = new VBox(tabs, bottom);
        root.getStyleClass().add("guide");
        Scene scene = new Scene(root, 800, 620);
        scene.getStylesheets().add(FxApp.class.getResource("theme.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    /** One tab's content: an asset type, or one of the three ideas. */
    private static ScrollPane page(AdWiseApp app, int k) {
        VBox box;
        if (k < ASSET_TYPES) box = typePage(app, k);
        else if (TYPES[k].equals("VOLATILITY")) box = volatilityPage(app);
        else if (TYPES[k].equals("SHARPE")) box = sharpePage(app);
        else box = rebalancePage(app);
        box.setPadding(new Insets(18, 22, 18, 22));
        ScrollPane sp = new ScrollPane(box);
        sp.setFitToWidth(true);
        return sp;
    }

    /** An asset type's tab. */
    private static VBox typePage(AdWiseApp app, int k) {
        Label title = new Label(TITLES[k]);
        title.getStyleClass().add("title");
        Label line = new Label(ONE_LINE[k]);
        line.getStyleClass().add("result-text");
        line.setWrapText(true);

        // average yearly return and volatility of this type's assets in AdWise's data
        Asset[] all = app.allAssets();
        double ret = 0, vol = 0;
        int n = 0;
        String names = "";
        for (int i = 0; i < all.length; i++) {
            Asset a = all[i];
            if (!a.isActive() || !a.typeCode().equals(TYPES[k])) continue;
            double[] s = app.assetStats(a);                    // {return, volatility, 12-month change}
            ret += s[0];
            vol += s[1];
            n++;
            names += (names.isEmpty() ? "" : "\n") + "• " + a.getName()
                    + (a.isShariahCompliant() ? "" : "  (not Shariah-compliant)");
        }
        if (n > 0) {
            ret /= n;
            vol /= n;
        }

        FlowPane figures = new FlowPane(12, 12,
                figure("Risk level", null, 0, null, RISK_WORDS[k]),
                figure("Average return", "a year, 2023-2026", ret, v -> String.format("%.1f%%", v * 100), null),
                figure("Average volatility", "how much it swings a year", vol, v -> String.format("%.1f%%", v * 100), null),
                figure("In AdWise", "to choose from", n, v -> String.format("%.0f", v), null));

        return new VBox(12, title, line, riskMeter(k), figures,
                section("How it earns"), text(HOW_IT_EARNS[k]),
                section("What makes it Shariah-compliant"), text(SHARIAH[k]),
                section("Good for"), text(GOOD_FOR[k]),
                section("In AdWise"), text(n == 0 ? "None at the moment." : names),
                note("Averages of AdWise's assets of this kind, from their monthly prices "
                        + "Dec 2023 to Nov 2026. Past results do not promise future returns."));
    }

    // ---------------- the three ideas ----------------

    private static VBox volatilityPage(AdWiseApp app) {
        double[] typeVol = averageVolatility(app);
        Investor inv = investor(app);
        Portfolio p = app.myPortfolio();
        RiskProfile profile = inv == null ? null : inv.getProfile();
        double mine = p == null ? Double.NaN : app.portfolioStats(p)[1];

        FlowPane figures = new FlowPane(12, 12,
                p == null ? figure("Your portfolio", "no portfolio yet", 0, null, "-")
                          : figure("Your portfolio", "swings a year", mine, PCT, null),
                profile == null ? figure("Your limit", "take the risk quiz", 0, null, "-")
                                : figure("Your limit", titleCase(profile.name()) + " profile",
                                         profile.maxVolatility(), PCT, null),
                figure("Money market", "calmest kind", typeVol[3], PCT, null),
                figure("Shares", "wildest kind", typeVol[0], PCT, null));

        // a bar for each kind of investment, and one for the investor's portfolio
        double widest = 0;
        for (int i = 0; i < ASSET_TYPES; i++) widest = Math.max(widest, typeVol[i]);
        if (!Double.isNaN(mine)) widest = Math.max(widest, mine);
        VBox bars = new VBox(6);
        for (int i = 0; i < ASSET_TYPES; i++) bars.getChildren().add(bar(TITLES[i], typeVol[i], widest, false));
        if (!Double.isNaN(mine)) bars.getChildren().add(bar("Your portfolio", mine, widest, true));

        return new VBox(12, heading("Volatility", "How much a price swings in a year: AdWise's measure of risk."),
                figures, section("How much each kind swings"), bars,
                section("How AdWise works it out"),
                text("From 36 monthly prices. Each month's return is (this month's price - last month's price) "
                        + "/ last month's price. Volatility is how spread out those returns are (their standard "
                        + "deviation), multiplied by the square root of 12 to make it yearly."),
                text("For a whole portfolio AdWise also counts how the assets move together. Sukuk and shares "
                        + "do not rise and fall at the same time, so a mix of them swings less than the shares "
                        + "alone. That is why spreading money out lowers risk."),
                section("What the number means"),
                text("A volatility of 10% means the value often ends a year about 10% above or below where it "
                        + "was heading; in bad years the fall can be larger. A higher number means a bumpier ride."),
                section("In AdWise"),
                text("Your risk profile sets the most your whole portfolio may swing: Conservative 6%, "
                        + "Moderate 12%, Aggressive 20% a year. The optimiser only proposes mixes inside your limit."),
                note("Averages of AdWise's assets of each kind, from their monthly prices Dec 2023 to Nov 2026."));
    }

    private static VBox sharpePage(AdWiseApp app) {
        Portfolio p = app.myPortfolio();
        double rf = app.riskFreeRate();
        FlowPane figures;
        String worked;
        if (p == null) {
            figures = new FlowPane(12, 12, figure("Risk-free return", "BNM's OPR", rf, PCT2, null));
            worked = "Build a portfolio to see your own Sharpe ratio worked out here.";
        } else {
            double[] s = app.portfolioStats(p);                 // {return, volatility, Sharpe}
            figures = new FlowPane(12, 12,
                    figure("Your expected return", "a year", s[0], PCT, null),
                    figure("Risk-free return", "BNM's OPR", rf, PCT2, null),
                    figure("Your volatility", "a year", s[1], PCT, null),
                    figure("Your Sharpe ratio", "= (return - risk-free) / volatility", s[2],
                           v -> String.format("%.2f", v), null));
            worked = String.format("Yours: (%.1f%% - %.2f%%) / %.1f%% = %.2f.",
                    s[0] * 100, rf * 100, s[1] * 100, s[2]);
        }
        Label formula = new Label("Sharpe ratio = (expected return - risk-free return) / volatility");
        formula.getStyleClass().add("card-heading");

        return new VBox(12, heading("Sharpe ratio", "How much extra return you get for each unit of risk."),
                figures, formula, text(worked),
                section("Why subtract the risk-free return"),
                text("You could earn the risk-free return without taking any risk at all. AdWise uses "
                        + app.riskFreeSource() + ". Only the return above it is a reward for the risk you take."),
                section("How to read it"),
                text("Higher is better: more return for the same swings. As a rough guide, above 1 is good, "
                        + "between 0 and 1 means the extra return is small for the risk, and below 0 means it "
                        + "earned less than the risk-free return."),
                section("How AdWise uses it"),
                text("AdWise shows the Sharpe ratio of every proposal so you can compare mixes. To choose "
                        + "one, the optimiser tries 20,000 random mixes of the assets you pick, throws out every "
                        + "mix that breaks a rule (more than 40% in one asset, or over your profile's volatility "
                        + "or shares-and-REITs limit) and keeps the one with the best score for your profile: "
                        + "its return minus a penalty for risk, a bigger penalty for a Conservative investor "
                        + "than an Aggressive one. That mix usually has a high Sharpe ratio, but a careful "
                        + "investor may give up a little of it for a steadier ride."),
                note("Expected return and volatility come from past monthly prices and do not promise "
                        + "future returns."));
    }

    private static VBox rebalancePage(AdWiseApp app) {
        Portfolio p = app.myPortfolio();
        FlowPane figures;
        String yours;
        if (p == null) {
            figures = new FlowPane(12, 12, figure("Drift limit", "points from target", 5, v -> String.format("%.0f", v), null));
            yours = "Build a portfolio and its holdings will be checked against their targets here.";
        } else {
            double[] drift = app.drift(p);
            int off = 0;
            double biggest = 0;
            String which = "";
            for (int i = 0; i < drift.length; i++) {
                if (Math.abs(drift[i]) > RebalanceService.DRIFT_LIMIT) off++;
                if (Math.abs(drift[i]) >= Math.abs(biggest)) {
                    biggest = drift[i];
                    which = p.get(i).getAsset().getName();
                }
            }
            figures = new FlowPane(12, 12,
                    figure("Holdings off target", "more than 5 points away", off, v -> String.format("%.0f", v), null),
                    figure("Biggest drift", which, biggest * 100, v -> String.format("%+.1f pts", v), null),
                    figure("Drift limit", "points from target", 5, v -> String.format("%.0f", v), null));
            yours = off == 0 ? "Every holding is within 5 points of its target, so nothing needs doing now."
                             : off + " of your holdings drifted more than 5 points. Open Rebalance to see the trades.";
        }

        return new VBox(12, heading("Rebalancing", "Bringing your portfolio back to its target weights."),
                figures, text(yours),
                section("Why weights drift"),
                text("Prices move every month, so what you hold changes share. If shares rise faster than "
                        + "sukuk, shares become a bigger part of your portfolio than planned, and the portfolio "
                        + "swings more than your risk profile allows."),
                section("An example"),
                text("Target: 40% shares and 60% sukuk. Shares then rise 30% while sukuk stay level. RM40 of "
                        + "shares is now RM52, so shares are 52 / 112 = 46% of the portfolio: 6 points over. "
                        + "Rebalancing sells some shares and buys sukuk until it is back to 40% and 60%."),
                section("How AdWise does it"),
                text("AdWise flags any holding more than 5 points from its target on the Dashboard. Rebalance "
                        + "sells what grew and buys what shrank at today's prices, so the total value stays the "
                        + "same, and records it in your transactions. The targets are the weights the optimiser "
                        + "chose for your risk profile."));
    }

    // ---------------- helpers for the idea tabs ----------------

    private static final CountingLabel.Format PCT = v -> String.format("%.1f%%", v * 100);
    private static final CountingLabel.Format PCT2 = v -> String.format("%.2f%%", v * 100);   // the OPR, e.g. 2.75%

    private static VBox heading(String titleText, String oneLine) {
        Label t = new Label(titleText);
        t.getStyleClass().add("title");
        Label l = new Label(oneLine);
        l.getStyleClass().add("result-text");
        l.setWrapText(true);
        return new VBox(8, t, l);
    }

    /** Average volatility of AdWise's active assets of each type, in TYPES order. */
    private static double[] averageVolatility(AdWiseApp app) {
        double[] sum = new double[ASSET_TYPES];
        int[] count = new int[ASSET_TYPES];
        Asset[] all = app.allAssets();
        for (int i = 0; i < all.length; i++) {
            if (!all[i].isActive()) continue;
            for (int k = 0; k < ASSET_TYPES; k++) {
                if (all[i].typeCode().equals(TYPES[k])) {
                    sum[k] += app.assetStats(all[i])[1];
                    count[k]++;
                }
            }
        }
        for (int k = 0; k < ASSET_TYPES; k++) if (count[k] > 0) sum[k] /= count[k];
        return sum;
    }

    /** One row of the volatility bar chart: a name, a bar as long as the value, the value. */
    private static HBox bar(String name, double value, double widest, boolean mine) {
        Label n = new Label(name);
        n.setMinWidth(120);
        Region b = new Region();
        b.setPrefSize(Math.max(4, 360 * value / (widest == 0 ? 1 : widest)), 14);
        b.getStyleClass().add(mine ? "bar-mine" : "meter-on");
        HBox row = new HBox(10, n, b, new CountingLabel(null, value, PCT));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Investor investor(AdWiseApp app) {
        return app.currentUser() instanceof Investor ? (Investor) app.currentUser() : null;
    }

    /** A figure tile whose number counts up, or a word if value is not a number. */
    private static VBox figure(String caption, String detail, double value, CountingLabel.Format f, String word) {
        Label c = note(caption);
        Label v = word != null ? new Label(word) : new CountingLabel(null, value, f);
        v.getStyleClass().add("result-text");
        VBox t = new VBox(3, c, v);
        if (detail != null) t.getChildren().add(note(detail));
        t.getStyleClass().add("tile");
        t.setPrefWidth(130);
        return t;
    }

    /** Four bars from "very low" to "high"; the bars up to this type's level are filled. */
    private static HBox riskMeter(int k) {
        int level = ASSET_TYPES - k;                            // shares 4, REITs 3, sukuk 2, money market 1
        HBox meter = new HBox(4);
        meter.setAlignment(Pos.CENTER_LEFT);
        for (int i = 1; i <= 4; i++) {
            Region bar = new Region();
            bar.setPrefSize(46, 10);
            bar.getStyleClass().add(i <= level ? "meter-on" : "meter-off");
            meter.getChildren().add(bar);
        }
        Label words = note("  Risk: " + RISK_WORDS[k].toLowerCase());
        meter.getChildren().add(words);
        return meter;
    }

    private static String titleCase(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private static Label section(String s) {
        Label l = new Label(s);
        l.getStyleClass().add("section-title");
        return l;
    }

    private static Label text(String s) {
        Label l = new Label(s);
        l.setWrapText(true);
        return l;
    }

    private static Label note(String s) {
        Label l = new Label(s);
        l.getStyleClass().add("note-text");
        l.setWrapText(true);
        return l;
    }
}
