package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class TransactionsView {

    public static Parent create(Router r) {
        return Screens.todo("Transactions",
            "GridPane of r.app().myTransactions(): date, type, amount, detail. Empty state when there are none.");
    }
}
