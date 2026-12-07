package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.quant.OptimizerResult;
import my.edu.um.adwise.ui.Router;
import my.edu.um.adwise.ui.widgets.AllocationChart;

/**
 * Pick assets, let the optimiser propose weights, adjust them, then invest.
 * Owner: A
 */
public class BuildView {

    public static Parent create(Router r) {
        Investor inv = (Investor) r.app().currentUser();
        if (inv.getProfile() == null) {                  // the optimiser needs a risk profile
            Button quiz = Screens.primary("Take the risk quiz");
            quiz.setOnAction(e -> r.show(Screen.QUIZ));
            return Screens.page("Build Portfolio",
                    new Label("Take the risk quiz first. Your answers set how much risk "
                            + "the proposed portfolio may take."), quiz);
        }
        Asset[] assets = r.app().browseAssets();

        // ---- step 1: amount and assets ----
        TextField amount = new TextField();
        amount.setPromptText("Amount in RM (minimum 100)");
        amount.setMaxWidth(260);
        Label cash = Screens.note("Cash available: " + Screens.money(inv.getCash())
                + (r.app().myPortfolio() == null ? ""
                   : ", plus your current portfolio, which is sold first if you build a new one."));

        CheckBox[] picks = new CheckBox[assets.length];
        FlowPane pickBox = new FlowPane(12, 10);
        for (int i = 0; i < assets.length; i++) {
            picks[i] = new CheckBox(assets[i].getName() + "  ·  " + assets[i].typeCode()
                    + (assets[i].isShariahCompliant() ? "" : "  (not Shariah)"));
            Screens.option(picks[i]);
            picks[i].setPrefWidth(330);
            pickBox.getChildren().add(picks[i]);
        }

        VBox step1 = new VBox(10, Screens.section("1. How much, and in what?"),
                amount, cash, Screens.note("Pick at least 3 assets:"), pickBox);
        step1.getStyleClass().add("card");

        // ---- step 2: proposal (filled in by Propose) ----
        VBox step2 = new VBox(10);
        Button propose = Screens.primary("Propose weights");
        propose.setOnAction(e -> {
            int n = 0;
            for (int i = 0; i < picks.length; i++) if (picks[i].isSelected()) n++;
            Asset[] chosen = new Asset[n];
            int k = 0;
            for (int i = 0; i < picks.length; i++) if (picks[i].isSelected()) chosen[k++] = assets[i];
            try {
                OptimizerResult res = r.app().proposePortfolio(chosen, n);
                showProposal(r, step2, chosen, n, res, amount);
                propose.getStyleClass().remove("primary");   // Invest is now the main action
                propose.setText("Propose again");
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });

        return Screens.page("Build Portfolio",
                Screens.shariahSwitch(r, () -> r.show(Screen.BUILD)),   // reload the asset list
                Screens.guideButton(r),
                step1, propose, step2);
    }

    /** Editable weights, a pie that follows them, the optimiser's numbers, and Invest. */
    private static void showProposal(Router r, VBox box, Asset[] chosen, int n,
                                     OptimizerResult res, TextField amount) {
        box.getChildren().clear();
        box.getStyleClass().setAll("card");

        String[] labels = Screens.names(chosen, n);
        String[] types = Screens.types(chosen, n);
        AllocationChart chart = Screens.allocation(chosen, res.weights, n);
        GridPane grid = Screens.grid("Asset", "Type", "Weight %");
        TextField[] fields = new TextField[n];
        for (int i = 0; i < n; i++) {
            // not String.format: on a laptop set to German it would write 39,5,
            // which Double.parseDouble cannot read back
            fields[i] = new TextField("" + Math.round(res.weights[i] * 1000) / 10.0);
            fields[i].setPrefWidth(80);
            fields[i].textProperty().addListener((obs, old, now) -> {
                double[] w = readWeights(fields, n);
                if (w != null) chart.setData(w, labels, types, n);   // redraw as weights are typed
            });
            Label name = new Label(chosen[i].getName());
            name.setWrapText(true);
            name.setMaxWidth(220);
            Screens.row(grid, i + 1, name,
                    new Label(chosen[i].typeCode()), fields[i]);
        }

        Label stats = new Label("Expected return " + Screens.pct(res.expectedReturn)
                + " a year  ·  Volatility " + Screens.pct(res.volatility)
                + "  ·  Sharpe ratio " + String.format("%.2f", res.sharpe));
        stats.getStyleClass().add("result-text");
        Label how = Screens.note("Picked from " + res.sampleCount + " random mixes that obey every rule "
                + "(max 40% each, your profile's risk and equity limits). You can adjust the weights; "
                + "they must add up to 100%. The Sharpe ratio uses " + r.app().riskFreeSource()
                + " as the risk-free return.");

        Button invest = Screens.primary("Invest");
        invest.setOnAction(e -> {
            double[] w = readWeights(fields, n);
            if (w == null) {
                r.showInfo("Enter every weight as a number, for example 25.0.");
                return;
            }
            try {
                double amt = r.app().parseAmount(amount.getText());
                r.app().invest(chosen, w, n, amt);
                r.showInfo("Invested " + Screens.money(amt) + " in " + n + " assets.");
                r.show(Screen.PORTFOLIO);
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });

        box.getChildren().addAll(Screens.section("2. Proposed portfolio"), stats,
                new HBox(14, Screens.infoLink(r, "What is volatility?", "VOLATILITY"),
                        Screens.infoLink(r, "What is the Sharpe ratio?", "SHARPE")),
                new FlowPane(24, 16, grid, chart), how, invest);   // the chart moves under the table if narrow
    }

    /**
     * Weight fields as fractions (25.0 -> 0.25), or null if any is not a number.
     * A comma is read as a decimal point, so 25,5 works too.
     */
    private static double[] readWeights(TextField[] fields, int n) {
        double[] w = new double[n];
        for (int i = 0; i < n; i++) {
            String text = fields[i].getText().trim().replace(',', '.');
            try {
                w[i] = Double.parseDouble(text) / 100;
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return w;
    }
}
