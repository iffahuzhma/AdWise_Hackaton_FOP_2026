package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Label;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class DashboardView {

    public static Parent create(Router r) {
        Investor inv = (Investor) r.app().currentUser();
        String profile = inv.getProfile() == null ? "Not set: take the risk quiz first"
                                                  : inv.getProfile().name();
        String body = "Risk profile: " + profile
                + "\nShariah-only mode: " + (inv.isShariahOnly() ? "on" : "off")
                + "\nCash: RM" + String.format("%.2f", inv.getCash());
        // TODO(A): portfolio value, a small pie, a rebalance warning if
        //          r.app().needsRebalance(r.app().myPortfolio()), a Shariah-mode toggle
        //          calling r.app().setShariahOnly(...)
        return Screens.page("Welcome, " + inv.getUsername(), new Label(body));
    }
}
