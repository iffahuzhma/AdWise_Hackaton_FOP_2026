package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.portfolio.Transaction;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/**
 * The investor's home: key figures, their risk limits, a zakat estimate,
 * the next step and their latest activity. Owner: A
 */
public class DashboardView {

    public static Parent create(Router r) {
        Investor inv = (Investor) r.app().currentUser();
        Portfolio p = r.app().myPortfolio();

        // ---- four key figures ----
        double wealth = r.app().myWealth();
        VBox gainTile;
        if (p == null) {
            gainTile = Screens.tile("Gain or loss", "-", "after you invest");
        } else {
            double gain = p.totalValue() - p.getInvested();
            gainTile = Screens.tile("Gain or loss", Screens.signedMoney(gain),
                    Screens.pct(gain / p.getInvested()) + " since " + p.getDate());
        }
        FlowPane figures = Screens.tiles(
                Screens.tile("Total wealth", Screens.money(wealth), "cash + portfolio"),
                Screens.tile("Cash", Screens.money(inv.getCash()), "ready to invest"),
                Screens.tile("Portfolio value", p == null ? "-" : Screens.money(p.totalValue()),
                        p == null ? "no portfolio yet" : p.count() + " holdings"),
                gainTile);

        VBox page = new VBox(16, figures, new FlowPane(16, 16, profileCard(r, inv, p), zakatCard(r)));

        if (p != null && r.app().needsRebalance(p)) {
            Label warn = new Label("Your portfolio has drifted more than 5 points from its target. "
                    + "Open Rebalance to fix it.");
            warn.getStyleClass().add("status-bad");
            warn.setWrapText(true);
            page.getChildren().add(warn);
        }

        // ---- one next step, depending on how far the investor has got ----
        Label badge = new Label(inv.getProfile() == null ? "NEW" : "NEXT");
        badge.getStyleClass().add("badge");
        Button next;
        if (inv.getProfile() == null) {
            next = go(r, "Take the risk quiz", Screen.QUIZ);
        } else if (p == null) {
            next = go(r, "Build my portfolio", Screen.BUILD);
        } else if (r.app().needsRebalance(p)) {
            next = go(r, "Rebalance my portfolio", Screen.REBALANCE);
        } else {
            next = go(r, "See my portfolio", Screen.PORTFOLIO);
        }
        page.getChildren().addAll(Screens.section("Next step"), new HBox(10, badge, next),
                Screens.section("Recent activity"), recentActivity(r));

        return Screens.page("Welcome, " + inv.getUsername() + "!", page);
    }

    /** The risk profile, what it allows, and how the portfolio compares. */
    private static VBox profileCard(Router r, Investor inv, Portfolio p) {
        RiskProfile profile = inv.getProfile();
        Label heading = new Label("Risk profile: " + (profile == null
                ? "not set yet" : Screens.titleCase(profile.name())));
        heading.getStyleClass().add("card-heading");
        VBox card = new VBox(8, heading);

        if (profile == null) {
            card.getChildren().add(Screens.note("Take the 5-question quiz to find out how much "
                    + "risk suits you. Your portfolio will be built within its limits."));
        } else {
            Label advice = new Label(profile.getAdvice());
            advice.setWrapText(true);
            card.getChildren().addAll(advice,
                    new Label("Volatility limit: " + Screens.pct(profile.maxVolatility()) + " a year"),
                    new Label("Shares and REITs: at most " + Screens.pct(profile.maxEquityShare())));
            if (p != null) {
                double vol = r.app().portfolioStats(p)[1];
                Label now = new Label("Your portfolio now: " + Screens.pct(vol) + " volatility, "
                        + Screens.pct(p.equityShare()) + " in shares and REITs");
                now.getStyleClass().add(vol <= profile.maxVolatility() ? "status-ok" : "status-bad");
                now.setWrapText(true);
                card.getChildren().add(now);
            }
        }

        CheckBox shariah = new CheckBox("Shariah-only mode: show and allow compliant assets only");
        shariah.setSelected(inv.isShariahOnly());
        shariah.setWrapText(true);
        shariah.setOnAction(e -> r.app().setShariahOnly(shariah.isSelected()));
        card.getChildren().add(shariah);

        card.getStyleClass().add("card");
        card.setPrefWidth(380);
        return card;
    }

    /** 2.5% of wealth once it reaches the nisab. */
    private static VBox zakatCard(Router r) {
        double wealth = r.app().myWealth();
        double nisab = r.app().nisab();
        double due = r.app().zakatDue();

        Label heading = new Label("Zakat estimate");
        heading.getStyleClass().add("card-heading");
        Label amount = new Label(due > 0 ? Screens.money(due) + " due" : "None due yet");
        amount.getStyleClass().add("result-text");
        Label explain = new Label(due > 0
                ? "Your wealth of " + Screens.money(wealth) + " is above the nisab of "
                  + Screens.money(nisab) + ", so zakat is 2.5% of it."
                : "Your wealth of " + Screens.money(wealth) + " is "
                  + Screens.pct(wealth / nisab) + " of the nisab (" + Screens.money(nisab)
                  + "). Zakat of 2.5% starts once you reach it.");
        explain.setWrapText(true);

        VBox card = new VBox(8, heading, amount, explain,
                Screens.note("Nisab: " + r.app().nisabSource() + ". An estimate only: zakat is due "
                        + "on wealth held for one lunar year (haul). Check with your state zakat body."));
        card.getStyleClass().add("card");
        card.setPrefWidth(340);
        return card;
    }

    /** The latest 3 transactions, newest first, with a link to the full list. */
    private static VBox recentActivity(Router r) {
        Transaction[] tx = r.app().myTransactions();
        if (tx.length == 0)
            return new VBox(Screens.note("Nothing yet. Your investments and rebalances will show here."));

        GridPane grid = Screens.grid("Date", "Type", "Amount", "Detail");
        int shown = Math.min(3, tx.length);
        for (int i = 0; i < shown; i++)
            Screens.row(grid, i + 1, new Label(tx[i].getDate()),
                    new Label(Screens.titleCase(tx[i].getType())),
                    new Label(Screens.money(tx[i].getAmount())), new Label(tx[i].getDetail()));
        Button all = new Button(tx.length == 1 ? "See transactions" : "See all " + tx.length + " transactions");
        all.setOnAction(e -> r.show(Screen.TRANSACTIONS));
        return new VBox(10, grid, all);
    }

    private static Button go(Router r, String text, Screen s) {
        Button b = Screens.primary(text);
        b.setOnAction(e -> r.show(s));
        return b;
    }
}
