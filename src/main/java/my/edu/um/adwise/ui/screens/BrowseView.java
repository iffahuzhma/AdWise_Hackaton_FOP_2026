package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class BrowseView {

    public static Parent create(Router r) {
        return Screens.todo("Browse assets",
            "A GridPane row per asset from r.app().browseAssets(): name, type badge from riskCategory(), Shariah status, describe(), latest price. A checkbox per row to pick candidates for Build. Shariah toggle at the top.");
    }
}
