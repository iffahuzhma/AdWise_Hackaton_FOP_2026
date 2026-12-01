package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import my.edu.um.adwise.model.portfolio.Transaction;
import my.edu.um.adwise.ui.Router;

/** The investor's history, newest first. Owner: A */
public class TransactionsView {

    public static Parent create(Router r) {
        Transaction[] tx = r.app().myTransactions();
        if (tx.length == 0)
            return Screens.page("Transactions", new Label("No transactions yet."));

        GridPane grid = Screens.grid("Date", "Type", "Amount", "Detail");
        for (int i = 0; i < tx.length; i++)
            Screens.row(grid, i + 1, new Label(tx[i].getDate()), new Label(tx[i].getType()),
                    new Label(Screens.money(tx[i].getAmount())), new Label(tx[i].getDetail()));
        return Screens.page("Transactions", grid);
    }
}
