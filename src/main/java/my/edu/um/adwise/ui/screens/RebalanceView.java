package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/** Rule 9: shows each holding's drift from target and rebalances on request. Owner: A */
public class RebalanceView {

    public static Parent create(Router r) {
        Portfolio p = r.app().myPortfolio();
        if (p == null) {
            Button build = Screens.primary("Build a portfolio");
            build.setOnAction(e -> r.show(Screen.BUILD));
            return Screens.page("Rebalance", new Label("Build a portfolio first."), build);
        }

        double[] drift = r.app().drift(p);
        GridPane grid = Screens.grid("Asset", "Target", "Current", "Drift", "Status");
        int flagged = 0;
        for (int i = 0; i < p.count(); i++) {
            boolean off = Math.abs(drift[i]) > 0.05;
            if (off) flagged++;
            Label status = new Label(off ? "Rebalance" : "OK");
            status.getStyleClass().add(off ? "status-bad" : "status-ok");
            Screens.row(grid, i + 1, new Label(p.get(i).getAsset().getName()),
                    new Label(Screens.pct(p.get(i).getTargetWeight())),
                    new Label(Screens.pct(p.currentWeight(i))),
                    new Label(String.format("%+.1f pts", drift[i] * 100)),
                    status);
        }

        Label summary = new Label(flagged == 0
                ? "All holdings are within 5 points of their target."
                : flagged + " holding(s) drifted more than 5 points from target. Consider rebalancing.");
        summary.getStyleClass().add(flagged == 0 ? "status-ok" : "status-bad");

        Button rebalance = flagged == 0 ? new Button("Rebalance anyway")   // nothing urgent: plain button
                                        : Screens.primary("Rebalance now");
        rebalance.setOnAction(e -> {
            r.app().rebalance();
            r.showInfo("Done. Every holding is back at its target weight.");
            r.show(Screen.REBALANCE);
        });

        return Screens.page("Rebalance", grid, summary, rebalance,
                Screens.note("Prices move when the admin adds a new month's price. "
                        + "Rebalancing sells what grew and buys what shrank, at today's prices."));
    }
}
