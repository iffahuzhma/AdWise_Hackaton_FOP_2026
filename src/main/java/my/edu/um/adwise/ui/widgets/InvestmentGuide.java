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
import my.edu.um.adwise.ui.FxApp;

/**
 * A pop-up window with one tab for each of the four kinds of investment in
 * AdWise: shares, Islamic REITs, sukuk funds and money market. Each tab says
 * what it is, how it earns, what makes it Shariah-compliant, and how risky it
 * has been in AdWise's own price data, with the assets you can pick. The
 * figures count up each time a tab is opened.
 * Owner: A
 */
public class InvestmentGuide {

    private static final String[] TYPES = { "STOCK", "REIT", "BOND", "MMF" };
    private static final String[] TITLES = { "Shares", "Islamic REITs", "Sukuk funds", "Money market" };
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
        stage.setTitle("AdWise · What you can invest in");
        Button close = new Button("Close");
        close.getStyleClass().add("primary");
        close.setOnAction(e -> stage.close());
        HBox bottom = new HBox(close);
        bottom.setAlignment(Pos.CENTER_RIGHT);
        bottom.setPadding(new Insets(10, 16, 14, 16));
        VBox root = new VBox(tabs, bottom);
        root.getStyleClass().add("guide");
        Scene scene = new Scene(root, 640, 600);
        scene.getStylesheets().add(FxApp.class.getResource("theme.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    /** One tab's content. */
    private static ScrollPane page(AdWiseApp app, int k) {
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

        VBox box = new VBox(12, title, line, riskMeter(k), figures,
                section("How it earns"), text(HOW_IT_EARNS[k]),
                section("What makes it Shariah-compliant"), text(SHARIAH[k]),
                section("Good for"), text(GOOD_FOR[k]),
                section("In AdWise"), text(n == 0 ? "None at the moment." : names),
                note("Averages of AdWise's assets of this kind, from their monthly prices "
                        + "Dec 2023 to Nov 2026. Past results do not promise future returns."));
        box.setPadding(new Insets(18, 22, 18, 22));
        ScrollPane sp = new ScrollPane(box);
        sp.setFitToWidth(true);
        return sp;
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
        int level = TYPES.length - k;                           // shares 4, REITs 3, sukuk 2, money market 1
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
