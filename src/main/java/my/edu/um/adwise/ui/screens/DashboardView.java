package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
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
                ? "not set yet. Take the risk quiz first." : inv.getProfile().name()));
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

        FlowPane shortcuts = new FlowPane(10, 10,
                go(r, "Take risk quiz", Screen.QUIZ),
                go(r, "Browse assets", Screen.BROWSE),
                go(r, "Build portfolio", Screen.BUILD),
                go(r, "My portfolio", Screen.PORTFOLIO),
                go(r, "Rebalance", Screen.REBALANCE));

        return Screens.page("Welcome, " + inv.getUsername() + "!", summary, shortcuts);
    }

    private static Button go(Router r, String text, Screen s) {
        Button b = new Button(text);
        b.setOnAction(e -> r.show(s));
        return b;
    }
}
