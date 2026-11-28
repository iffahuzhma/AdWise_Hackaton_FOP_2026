package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class PortfolioView {

    public static Parent create(Router r) {
        return Screens.todo("My portfolio",
            "PieChartCanvas of current weights; total value, return, volatility, Sharpe; one WhyCard per holding using r.app().explain(p) and r.app().lastExplainerLabel(). Empty state when r.app().myPortfolio() is null.");
    }
}
