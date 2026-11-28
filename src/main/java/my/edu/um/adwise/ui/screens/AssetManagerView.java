package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class AssetManagerView {

    public static Parent create(Router r) {
        return Screens.todo("Asset manager",
            "GridPane of r.app().allAssets() with Active toggles (r.app().setAssetActive). Form to add an asset: type ChoiceBox (STOCK, REIT, BOND, MMF), id, name, sector, Shariah checkbox -> r.app().addAsset(...). 'Add month's price' field per asset -> r.app().addPrice(id, text). Catches InvalidInputException.");
    }
}
