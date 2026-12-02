package my.edu.um.adwise.ui.screens;

import javafx.concurrent.Task;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Holding;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;
import my.edu.um.adwise.ui.widgets.WhyCard;

/**
 * The investor's portfolio: value, pie, holdings and one "why" card per holding.
 * The explanations can take a few seconds (AI call), so they load on a
 * background thread while the rest of the screen is already showing.
 * Owner: A
 */
public class PortfolioView {

    public static Parent create(Router r) {
        Portfolio p = r.app().myPortfolio();
        if (p == null) {
            Button build = Screens.primary("Build a portfolio");
            build.setOnAction(e -> r.show(Screen.BUILD));
            return Screens.page("Your Portfolio", new Label("You have no portfolio yet."), build);
        }

        int n = p.count();
        double[] stats = r.app().portfolioStats(p);
        Label value = new Label("Value " + Screens.money(p.totalValue())
                + "  ·  invested " + Screens.money(p.getInvested()) + " on " + p.getDate());
        value.getStyleClass().add("result-text");
        Label risk = new Label("Expected return " + Screens.pct(stats[0])
                + " a year  ·  Volatility " + Screens.pct(stats[1])
                + "  ·  Sharpe ratio " + String.format("%.2f", stats[2]));

        String[] labels = new String[n];
        double[] weights = new double[n];
        GridPane grid = Screens.grid("Asset", "Type", "Units", "Value", "Target", "Now");
        for (int i = 0; i < n; i++) {
            Holding h = p.get(i);
            Asset a = h.getAsset();
            labels[i] = a.getName();
            weights[i] = p.currentWeight(i);
            Label name = new Label(a.getName());
            name.setWrapText(true);
            name.setMaxWidth(220);
            Screens.row(grid, i + 1, name, new Label(a.typeCode()),
                    new Label(String.format("%.4f", h.getUnits())),
                    new Label(Screens.money(h.currentValue())),
                    new Label(Screens.pct(h.getTargetWeight())),
                    new Label(Screens.pct(weights[i])));
        }

        // ---- why cards, loaded in the background ----
        // Asking the AI can take a few seconds. If we waited here, the whole window
        // would freeze, so a Task runs explain() on a second thread.
        // call() runs on that thread. setOnSucceeded runs back on the screen's
        // thread once the answer arrives, and fills in the cards.
        VBox cards = new VBox(8, new Label("Generating explanations..."));
        Label source = Screens.note("");
        Task<String[]> task = new Task<>() {
            @Override
            protected String[] call() {
                return r.app().explain(p);
            }
        };
        task.setOnSucceeded(e -> {
            String[] why = task.getValue();
            cards.getChildren().clear();
            for (int i = 0; i < n; i++) {
                Asset a = p.get(i).getAsset();
                cards.getChildren().add(new WhyCard(a.getName() + "  ·  "
                        + Screens.pct(p.get(i).getTargetWeight()),
                        why[i] == null ? "" : why[i]));
            }
            source.setText(r.app().lastExplainerLabel());
        });
        task.setOnFailed(e -> cards.getChildren().setAll(new Label("Explanations are unavailable.")));
        Thread t = new Thread(task);
        t.setDaemon(true);                      // don't keep the app open after closing
        t.start();

        return Screens.page("Your Portfolio", value, risk,
                new FlowPane(24, 16, grid, Screens.pie(labels, weights, n)),
                Screens.section("Why these assets?"), cards, source);
    }
}
