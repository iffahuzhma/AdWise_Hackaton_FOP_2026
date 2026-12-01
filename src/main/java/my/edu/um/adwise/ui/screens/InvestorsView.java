package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.ui.Router;

/** Admin: read-only list of investors. Owner: A */
public class InvestorsView {

    public static Parent create(Router r) {
        Investor[] all = r.app().allInvestors();
        GridPane grid = Screens.grid("Username", "Risk profile", "Shariah-only", "Cash");
        for (int i = 0; i < all.length; i++)
            Screens.row(grid, i + 1, new Label(all[i].getUsername()),
                    new Label(all[i].getProfile() == null ? "not set" : all[i].getProfile().name()),
                    new Label(all[i].isShariahOnly() ? "on" : "off"),
                    new Label(Screens.money(all[i].getCash())));
        return Screens.page("Investors", grid);
    }
}
