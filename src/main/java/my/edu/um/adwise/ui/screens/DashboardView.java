package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/** The investor's home: profile, cash, portfolio value and shortcuts. Owner: A */
public class DashboardView {

    public static Parent create(Router r) {
        Investor inv = (Investor) r.app().currentUser();
        Portfolio p = r.app().myPortfolio();

        Label profile = new Label("Risk profile: " + (inv.getProfile() == null
                ? "not set yet" : Screens.titleCase(inv.getProfile().name())));
        profile.getStyleClass().add("result-text");
        Label cash = new Label("Cash: " + Screens.money(inv.getCash()));
        Label value = new Label(p == null ? "Portfolio: none yet"
                : "Portfolio value: " + Screens.money(p.totalValue())
                  + "  (invested " + Screens.money(p.getInvested()) + " on " + p.getDate() + ")");

        CheckBox shariah = new CheckBox("Shariah-only mode: show and allow compliant assets only");
        shariah.setSelected(inv.isShariahOnly());
        shariah.setOnAction(e -> r.app().setShariahOnly(shariah.isSelected()));

        VBox summary = new VBox(10, profile, cash, value, shariah);
        summary.getStyleClass().add("card");

        if (p != null && r.app().needsRebalance(p)) {
            Label warn = new Label("Your portfolio has drifted more than 5 points from its target. "
                    + "Open Rebalance to fix it.");
            warn.getStyleClass().add("status-bad");
            warn.setWrapText(true);
            summary.getChildren().add(warn);
        }

        // ---- one next step, depending on how far the investor has got ----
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

        return Screens.page("Welcome, " + inv.getUsername() + "!", summary,
                Screens.section("Next step"), next);
    }

    private static Button go(Router r, String text, Screen s) {
        Button b = Screens.primary(text);
        b.setOnAction(e -> r.show(s));
        return b;
    }
}
