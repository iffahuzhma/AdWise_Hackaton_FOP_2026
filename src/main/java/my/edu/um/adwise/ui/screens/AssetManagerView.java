package my.edu.um.adwise.ui.screens;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/**
 * Admin: add assets, switch them on or off (never delete, so saved portfolios
 * still load) and add each month's price.
 * Owner: A
 */
public class AssetManagerView {

    public static Parent create(Router r) {
        TableView<Asset> table = new TableView<>();
        table.setPrefHeight(300);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(column("Code", a -> a.getId()));
        table.getColumns().add(column("Name", a -> a.getName()));
        table.getColumns().add(column("Type", a -> a.typeCode()));
        table.getColumns().add(column("Sector", a -> a.getSector()));
        table.getColumns().add(column("Shariah", a -> a.isShariahCompliant() ? "Compliant" : "Not compliant"));
        table.getColumns().add(column("Prices", a -> String.valueOf(a.getPrices().count())));
        table.getColumns().add(column("Latest", a -> String.format("%.4f", a.getPrices().latest())));
        table.getColumns().add(column("Status", a -> a.isActive() ? "Active" : "Inactive"));
        table.setItems(FXCollections.observableArrayList(r.app().allAssets()));

        // ---- selected asset: on/off and add a price ----
        Button toggle = new Button("Activate / deactivate selected");
        toggle.setOnAction(e -> {
            Asset a = table.getSelectionModel().getSelectedItem();
            if (a == null) { r.showInfo("Select an asset in the table first."); return; }
            try {
                r.app().setAssetActive(a.getId(), !a.isActive());
                r.show(Screen.ASSET_MANAGER);
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });
        TextField price = new TextField();
        price.setPromptText("This month's price");
        price.setPrefWidth(160);
        Button addPrice = new Button("Add price to selected");
        addPrice.setOnAction(e -> {
            Asset a = table.getSelectionModel().getSelectedItem();
            if (a == null) { r.showInfo("Select an asset in the table first."); return; }
            try {
                r.app().addPrice(a.getId(), price.getText());
                r.show(Screen.ASSET_MANAGER);
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });
        HBox selected = new HBox(10, toggle, price, addPrice);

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
        CheckBox compliant = new CheckBox("Shariah-compliant");
        compliant.setSelected(true);
        Button add = new Button("Add asset");
        add.getStyleClass().add("primary");
        add.setOnAction(e -> {
            try {
                r.app().addAsset(type.getValue(), id.getText(), name.getText(),
                        sector.getText(), compliant.isSelected());
                r.showInfo("Added. It needs 13 monthly prices before investors can pick it.");
                r.show(Screen.ASSET_MANAGER);
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });
        VBox form = new VBox(10, Screens.section("Add an asset"),
                new HBox(10, type, id, name, sector), new HBox(16, compliant, add));
        form.getStyleClass().add("card");

        Label note = Screens.note("Assets are deactivated, never deleted, so saved portfolios always reload.");
        return Screens.page("Asset Manager", table, selected, note, form);
    }

    interface Cell { String text(Asset a); }

    private static TableColumn<Asset, String> column(String title, Cell cell) {
        TableColumn<Asset, String> c = new TableColumn<>(title);
        c.setCellValueFactory(v -> new SimpleStringProperty(cell.text(v.getValue())));
        return c;
    }
}
