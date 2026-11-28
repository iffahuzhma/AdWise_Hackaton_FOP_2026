package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class BuildView {

    public static Parent create(Router r) {
        return Screens.todo("Build portfolio",
            "Amount field -> r.app().parseAmount(). 'Propose' -> r.app().proposePortfolio(chosen, n) and show the weights in editable fields with a live PieChartCanvas. 'Invest' -> r.app().invest(chosen, weights, n, amount), then open My portfolio. Catches RiskProfileNotSet, InvalidAmount, AllocationLimit, RiskLimitExceeded, NonCompliantAsset, InsufficientData. Stretch: frontier scatter from OptimizerResult.sampleVols / sampleReturns.");
    }
}
