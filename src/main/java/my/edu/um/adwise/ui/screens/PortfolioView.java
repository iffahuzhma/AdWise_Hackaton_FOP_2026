package my.edu.um.adwise.ui.screens;

import javafx.concurrent.Task;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.model.portfolio.Holding;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;
import my.edu.um.adwise.ui.widgets.CountingLabel;
import my.edu.um.adwise.ui.widgets.LineChartCanvas;
import my.edu.um.adwise.ui.widgets.WhyCard;

/**
 * The investor's portfolio: value, holdings, a bar chart of how it is split,
 * and one "why" card per holding.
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
        CountingLabel worth = new CountingLabel("portfolio.value", p.totalValue(), v -> "Value " + Screens.money(v));
        worth.getStyleClass().add("result-text");
        Label invested = new Label("  ·  invested " + Screens.money(p.getInvested()) + " on " + p.getDate());
        invested.getStyleClass().add("result-text");
        HBox value = new HBox(worth, invested);
        value.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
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

        Label rate = Screens.note("Sharpe ratio = (return - risk-free return) / volatility. "
                + "Risk-free return: " + r.app().riskFreeSource() + ".");

        HBox explain = new HBox(14, Screens.infoLink(r, "What is volatility?", "VOLATILITY"),
                Screens.infoLink(r, "What is the Sharpe ratio?", "SHARPE"));
        return Screens.page("Your Portfolio", Screens.priceBar(r, Screen.PORTFOLIO), value, risk, explain, rate,
                new FlowPane(24, 16, grid, Screens.allocation(held(p), weights, n)),
                Screens.section("Value over time"), valueChart(r, p),
                Screens.section("Why these assets?"), cards, source);
    }

    /** The assets held, in holding order. */
    private static Asset[] held(Portfolio p) {
        Asset[] out = new Asset[p.count()];
        for (int i = 0; i < p.count(); i++) out[i] = p.get(i).getAsset();
        return out;
    }

    /** Line chart of what today's holdings were worth each month, with what was invested. */
    private static VBox valueChart(Router r, Portfolio p) {
        double[] history = r.app().portfolioHistory(p);
        int months = history.length;
        PriceSeries first = p.get(0).getAsset().getPrices();

        // the month-end values, plus today's value as a last "Now" point if prices are live
        boolean live = false;
        for (int i = 0; i < p.count(); i++) if (p.get(i).getAsset().hasLivePrice()) live = true;
        int points = live ? months + 1 : months;
        double[] values = new double[points];
        String[] labels = new String[points];
        for (int k = 0; k < months; k++) {
            values[k] = history[k];
            labels[k] = LineChartCanvas.monthLabel(first.getStartMonth(), first.count() - months + k);
        }
        if (live) {
            values[months] = p.totalValue();
            labels[months] = "Now";
        }

        LineChartCanvas chart = new LineChartCanvas(560, 250);
        chart.setData(values, points, labels, p.getInvested(),
                "Invested " + Screens.money(p.getInvested()));

        String change = "";
        if (months >= 2) {
            double c = history[months - 1] / history[0] - 1;
            change = "Over these " + (months - 1) + " months, the same holdings went "
                    + (c >= 0 ? "up " : "down ") + Screens.pct(Math.abs(c)) + ". ";
        }
        VBox box = new VBox(8, chart, Screens.note(change
                + "Each point is what your holdings today would have been worth at that month's prices"
                + (live ? "; the last point, Now, is their value at today's prices. " : ". ")
                + "Past prices do not promise future returns."));
        box.getStyleClass().add("card");
        return box;
    }
}
