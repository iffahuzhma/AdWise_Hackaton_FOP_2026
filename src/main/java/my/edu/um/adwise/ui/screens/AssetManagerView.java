package my.edu.um.adwise.ui.screens;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/**
 * Admin: switch assets on or off (never delete, so saved portfolios still load),
 * add each month's price, and add new assets. One GridPane row per asset.
 * Owner: A
 */
public class AssetManagerView {

    public static Parent create(Router r) {
        Asset[] assets = r.app().allAssets();
        Node list = assets.length == 0 ? new Label("No assets yet. Add the first one below.")
                                       : table(r, assets);

        // ---- new asset ----
        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("STOCK", "REIT", "BOND", "MMF");
        type.setValue("STOCK");
        TextField id = new TextField();
        id.setPromptText("Code, e.g. TENAGA");
        TextField name = new TextField();
        name.setPromptText("Name");
        TextField sector = new TextField();
        sector.setPromptText("Sector");
        CheckBox compliant = Screens.option(new CheckBox("Shariah-compliant"));
        compliant.setSelected(true);
        Button add = new Button("Add asset");
        add.getStyleClass().add("primary");
        add.setOnAction(e -> {
            try {
                r.app().addAsset(type.getValue(), id.getText(), name.getText(),
                        sector.getText(), compliant.isSelected());
                r.showInfo("Added. It needs " + PriceSeries.MIN_PRICES
                        + " monthly prices before investors can pick it.");
                r.show(Screen.ASSET_MANAGER);
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });
        VBox form = new VBox(10, Screens.section("Add an asset"),
                new HBox(10, type, id, name, sector), new HBox(16, compliant, add));
        form.getStyleClass().add("card");

        Label note = Screens.note("Untick Active to hide an asset from investors. "
                + "Assets are never deleted, so saved portfolios always reload.");
        return Screens.page("Asset Manager", list, note, form);
    }

    /** One row per asset: details, an Active checkbox, and a box to add this month's price. */
    private static GridPane table(Router r, Asset[] assets) {
        GridPane grid = Screens.grid("Code", "Name", "Type", "Shariah", "Prices", "Latest",
                                     "Active", "Add this month's price");
        for (int i = 0; i < assets.length; i++) {
            Asset a = assets[i];

            CheckBox active = new CheckBox();
            active.setSelected(a.isActive());
            active.setOnAction(e -> {
                try {
                    r.app().setAssetActive(a.getId(), active.isSelected());
                    r.show(Screen.ASSET_MANAGER);
                } catch (AdWiseException ex) {
                    r.showError(ex);
                }
            });

            TextField price = new TextField();
            price.setPromptText("e.g. 4.25");
            price.setPrefWidth(90);
            Button addPrice = new Button("Add");
            addPrice.setOnAction(e -> {
                try {
                    r.app().addPrice(a.getId(), price.getText());
                    r.show(Screen.ASSET_MANAGER);
                } catch (AdWiseException ex) {
                    r.showError(ex);
                }
            });

            Screens.row(grid, i + 1,
                    new Label(a.getId()),
                    wrap(a.getName(), 200),
                    new Label(a.typeCode()),
                    new Label(a.isShariahCompliant() ? "Compliant" : "Not compliant"),
                    new Label(String.valueOf(a.getPrices().count())),
                    new Label(String.format("%.4f", a.getPrices().latest())),
                    active,
                    new HBox(6, price, addPrice));
        }
        return grid;
    }

    private static Label wrap(String text, double maxWidth) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMaxWidth(maxWidth);
        return l;
    }
}
