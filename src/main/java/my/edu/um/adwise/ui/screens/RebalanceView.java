package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class RebalanceView {

    public static Parent create(Router r) {
        return Screens.todo("Rebalance",
            "Table of holdings: target weight, current weight, drift from r.app().drift(p), flagged if over 5 points. 'Rebalance now' -> r.app().rebalance().");
    }
}
