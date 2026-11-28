package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class InvestorsView {

    public static Parent create(Router r) {
        return Screens.todo("Investors",
            "Read-only GridPane of r.app().allInvestors(): username, profile, Shariah mode, cash.");
    }
}
