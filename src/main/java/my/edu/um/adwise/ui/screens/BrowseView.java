package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/**
 * Every asset the investor may pick, with type, risk and Shariah status.
 * One GridPane row per asset, built from the array the facade returns.
 * Owner: A
 */
public class BrowseView {

    public static Parent create(Router r) {
        Investor inv = (Investor) r.app().currentUser();
        CheckBox shariah = new CheckBox("Shariah-only mode");
        shariah.setSelected(inv.isShariahOnly());
        shariah.setOnAction(e -> {
            r.app().setShariahOnly(shariah.isSelected());
            r.show(Screen.BROWSE);                       // reload the list
        });

        Asset[] assets = r.app().browseAssets();
        if (assets.length == 0)
            return Screens.page("Browse Assets", shariah,
                    new Label("No assets are available yet. Ask the admin to add some."));

        GridPane grid = Screens.grid("Code", "Name", "Type", "Risk", "Shariah", "Latest price", "About");
        for (int i = 0; i < assets.length; i++) {
            Asset a = assets[i];
            Label shariahLabel = new Label(a.isShariahCompliant() ? "Compliant" : "Not compliant");
            shariahLabel.getStyleClass().add(a.isShariahCompliant() ? "status-ok" : "status-bad");
            Label about = new Label(a.describe());
            about.setWrapText(true);
            about.setMaxWidth(320);
            Screens.row(grid, i + 1,
                    new Label(a.getId()),
                    new Label(a.getName()),
                    new Label(a.typeCode()),
                    new Label(a.riskCategory().toString().replace('_', ' ')),
                    shariahLabel,
                    new Label(String.format("RM %.4f", a.getPrices().latest())),
                    about);
        }

        Label hint = Screens.note("Pick the assets you want on the Build portfolio screen.");
        return Screens.page("Browse Assets", shariah, grid, hint);
    }
}
