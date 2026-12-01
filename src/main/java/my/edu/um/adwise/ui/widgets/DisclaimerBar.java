package my.edu.um.adwise.ui.widgets;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/** Top bar on every screen: the AdWise brand and the educational-simulator notice. Owner: A */
public class DisclaimerBar extends HBox {
    public DisclaimerBar(String text) {
        super(14);
        Label brand = new Label("AdWise");
        brand.getStyleClass().add("brand");
        Label l = new Label("Shariah-aware investment simulator  ·  " + text);
        getChildren().addAll(brand, l);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("disclaimer");
    }
}
