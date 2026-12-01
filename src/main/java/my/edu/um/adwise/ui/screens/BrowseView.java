package my.edu.um.adwise.ui.screens;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/** Every asset the investor may pick, with type, risk and Shariah status. Owner: A */
public class BrowseView {

    public static Parent create(Router r) {
        Investor inv = (Investor) r.app().currentUser();
        CheckBox shariah = new CheckBox("Shariah-only mode");
        shariah.setSelected(inv.isShariahOnly());
        shariah.setOnAction(e -> {
            r.app().setShariahOnly(shariah.isSelected());
            r.show(Screen.BROWSE);                       // reload the list
        });

        TableView<Asset> table = new TableView<>();
        table.setPrefHeight(420);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(column("Code", 1, a -> a.getId()));
        table.getColumns().add(column("Name", 2, a -> a.getName()));
        table.getColumns().add(column("Type", 1, a -> a.typeCode()));
        table.getColumns().add(column("Risk", 1, a -> a.riskCategory().toString().replace('_', ' ')));
        table.getColumns().add(column("Shariah", 1,
                a -> a.isShariahCompliant() ? "Compliant" : "Not compliant"));
        table.getColumns().add(column("Latest price", 1,
                a -> String.format("RM %.4f", a.getPrices().latest())));
        table.getColumns().add(column("About", 4, a -> a.describe()));
        table.setItems(FXCollections.observableArrayList(r.app().browseAssets()));

        Label hint = Screens.note("Pick the assets you want on the Build portfolio screen.");
        return Screens.page("Browse Assets", shariah, table, hint);
    }

    interface Cell { String text(Asset a); }

    private static TableColumn<Asset, String> column(String title, double width, Cell cell) {
        TableColumn<Asset, String> c = new TableColumn<>(title);
        c.setCellValueFactory(v -> new SimpleStringProperty(cell.text(v.getValue())));
        c.setPrefWidth(width * 90);
        return c;
    }
}
