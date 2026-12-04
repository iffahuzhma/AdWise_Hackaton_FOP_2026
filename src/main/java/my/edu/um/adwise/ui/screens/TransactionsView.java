package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import my.edu.um.adwise.model.portfolio.Transaction;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/** The investor's history, newest first, with a summary on top. Owner: A */
public class TransactionsView {

    public static Parent create(Router r) {
        Transaction[] tx = r.app().myTransactions();
        if (tx.length == 0) {
            Button build = Screens.primary("Build a portfolio");
            build.setOnAction(e -> r.show(Screen.BUILD));
            return Screens.page("Transactions",
                    new Label("No transactions yet."),
                    Screens.note("Every time you invest or rebalance, it is recorded here "
                            + "with the date and amount, and kept after you log out."),
                    build);
        }

        // ---- summary ----
        int invests = 0;
        int rebalances = 0;
        for (int i = 0; i < tx.length; i++) {
            if (tx[i].getType().equals("INVEST")) invests++;
            else if (tx[i].getType().equals("REBALANCE")) rebalances++;
        }
        Transaction first = tx[tx.length - 1];               // the list is newest first
        FlowPane figures = Screens.tiles(
                Screens.tile("Transactions", "" + tx.length, "in total"),
                Screens.tile("Investments", "" + invests, "new or rebuilt portfolios"),
                Screens.tile("Rebalances", "" + rebalances, "back to target weights"),
                Screens.tile("First invested", first.getDate(), Screens.money(first.getAmount())));

        GridPane grid = Screens.grid("Date", "Type", "Amount", "Detail");
        for (int i = 0; i < tx.length; i++)
            Screens.row(grid, i + 1, new Label(tx[i].getDate()),
                    new Label(Screens.titleCase(tx[i].getType())),
                    new Label(Screens.money(tx[i].getAmount())), new Label(tx[i].getDetail()));
        return Screens.page("Transactions", figures, grid,
                Screens.note("Newest first. A rebalance's amount is the portfolio's value when it ran."));
    }
}
