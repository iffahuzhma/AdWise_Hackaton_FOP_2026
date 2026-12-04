package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.portfolio.Transaction;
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
        double[] trade = r.app().rebalancePreview(p);      // units to buy (+) or sell (-)
        GridPane grid = Screens.grid("Asset", "Target", "Current", "Drift", "Status", "Rebalancing would");
        int flagged = 0;
        double sells = 0;
        double buys = 0;
        for (int i = 0; i < p.count(); i++) {
            boolean off = Math.abs(drift[i]) > 0.05;
            if (off) flagged++;
            Label status = new Label(off ? "Rebalance" : "OK");
            status.getStyleClass().add(off ? "status-bad" : "status-ok");

            double rm = trade[i] * p.get(i).getAsset().currentPrice();
            String action;
            if (Math.abs(rm) < 0.01) {
                action = "No change";
            } else if (trade[i] > 0) {
                action = String.format("Buy %.4f units (%s)", trade[i], Screens.money(rm));
                buys += rm;
            } else {
                action = String.format("Sell %.4f units (%s)", -trade[i], Screens.money(-rm));
                sells -= rm;
            }

            Screens.row(grid, i + 1, new Label(p.get(i).getAsset().getName()),
                    new Label(Screens.pct(p.get(i).getTargetWeight())),
                    new Label(Screens.pct(p.currentWeight(i))),
                    new Label(String.format("%+.1f pts", drift[i] * 100)),
                    status, new Label(action));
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

        FlowPane figures = Screens.tiles(
                Screens.tile("Holdings off target", flagged + " of " + p.count(), "more than 5 points away"),
                Screens.animatedTile("Would sell", "rebalance.sell", sells, Screens::money, "of what grew"),
                Screens.animatedTile("Would buy", "rebalance.buy", buys, Screens::money, "of what shrank"),
                Screens.tile("Last rebalanced", lastRebalanced(r), "target set on " + p.getDate()));

        return Screens.page("Rebalance", Screens.priceBar(r, Screen.REBALANCE), figures, grid, summary,
                Screens.infoLink(r, "What is rebalancing, and why do it?", "REBALANCE"), rebalance,
                Screens.note("Prices move when the admin adds a new month's price. "
                        + "Rebalancing sells what grew and buys what shrank, at today's prices."));
    }

    /** Date of the newest REBALANCE transaction, or "Never". */
    private static String lastRebalanced(Router r) {
        Transaction[] tx = r.app().myTransactions();         // newest first
        for (int i = 0; i < tx.length; i++)
            if (tx[i].getType().equals("REBALANCE")) return tx[i].getDate();
        return "Never";
    }
}
