package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;
import my.edu.um.adwise.ui.widgets.InvestmentGuide;
import my.edu.um.adwise.ui.widgets.LineChartCanvas;

/**
 * Every asset the investor may pick, with type, risk and Shariah status.
 * One GridPane row per asset, built from the array the facade returns.
 * The card on top shows one asset's figures and price chart; "View chart"
 * on a row switches it to that asset.
 * Owner: A
 */
public class BrowseView {

    public static Parent create(Router r) {
        Investor inv = (Investor) r.app().currentUser();
        HBox shariah = Screens.shariahSwitch(r, () -> r.show(Screen.BROWSE));   // reload the list

        Asset[] assets = r.app().browseAssets();
        if (assets.length == 0)
            return Screens.page("Browse Assets", shariah,
                    new Label("No assets are available yet. Ask the admin to add some."));

        VBox detail = new VBox(12);
        detail.getStyleClass().add("card");
        showDetail(r, detail, assets[0]);

        GridPane grid = Screens.grid("Code", "Asset", "Type", "Risk", "Shariah", "Price now", "");
        for (int i = 0; i < assets.length; i++) {
            Asset a = assets[i];
            Label shariahLabel = new Label(a.isShariahCompliant() ? "Compliant" : "Not compliant");
            shariahLabel.getStyleClass().add(a.isShariahCompliant() ? "status-ok" : "status-bad");
            Hyperlink view = new Hyperlink("View chart");
            view.setMinWidth(Region.USE_PREF_SIZE);         // never cut to "View ..."
            view.setOnAction(e -> showDetail(r, detail, a));
            Screens.row(grid, i + 1,
                    new Label(a.getId()),
                    Screens.nameCell(a.getName(), a.describe(), 320),
                    typeLink(r, a),
                    new Label(a.riskCategory().toString().replace('_', ' ')),
                    shariahLabel,
                    Screens.priceCell(a),
                    view);
        }

        Label hint = Screens.note("Pick the assets you want on the Build portfolio screen.");
        return Screens.page("Browse Assets", Screens.priceBar(r, Screen.BROWSE), shariah,
                Screens.guideButton(r), detail, grid, hint);
    }

    /** The asset's type as a link that opens the investment guide on that type's tab. */
    private static Hyperlink typeLink(Router r, Asset a) {
        Hyperlink link = new Hyperlink(a.typeCode());
        link.setMinWidth(Region.USE_PREF_SIZE);
        link.setOnAction(e -> InvestmentGuide.show(link.getScene().getWindow(), r.app(), a.typeCode()));
        return link;
    }

    /** Fills the top card with one asset's key figures and its monthly price chart. */
    private static void showDetail(Router r, VBox detail, Asset a) {
        double[] stats = r.app().assetStats(a);   // {yearly return, volatility, 12-month change}
        PriceSeries prices = a.getPrices();
        int n = prices.count();

        Label heading = new Label(a.getName() + "  (" + a.getId() + ")");
        heading.getStyleClass().add("card-heading");

        String change = Double.isNaN(stats[2]) ? "-"
                : (stats[2] >= 0 ? "+" : "") + Screens.pct(stats[2]);
        FlowPane figures = Screens.tiles(
                Screens.animatedTile("Price now", "detail." + a.getId(), a.currentPrice(),
                        v -> String.format("RM %.4f", v), n == 0 ? "no prices yet" : a.priceNote()),
                Screens.tile("Last 12 months", change, "price change"),
                Screens.tile("Average return", Screens.pct(stats[0]), "a year, from monthly prices"),
                Screens.tile("Volatility", Screens.pct(stats[1]), "how much it swings a year"));

        // the monthly closes, plus today's price as a last "Now" point if there is one
        int points = a.hasLivePrice() ? n + 1 : n;
        double[] values = new double[points];
        String[] months = new String[points];
        for (int i = 0; i < n; i++) {
            values[i] = prices.get(i);
            months[i] = LineChartCanvas.monthLabel(prices.getStartMonth(), i);
        }
        if (a.hasLivePrice()) {
            values[n] = a.currentPrice();
            months[n] = "Now";
        }
        LineChartCanvas chart = new LineChartCanvas(560, 240);
        chart.setData(values, points, months, Double.NaN, "");

        detail.getChildren().setAll(heading, Screens.note(a.describe()), figures,
                Screens.section("Monthly price"), chart,
                Screens.note("Past prices do not promise future returns."));
    }
}
