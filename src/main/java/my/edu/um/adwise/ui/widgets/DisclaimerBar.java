package my.edu.um.adwise.ui.widgets;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/** The educational-simulator notice shown on every screen. Owner: A */
public class DisclaimerBar extends HBox {
    public DisclaimerBar(String text) {
        Label l = new Label(text);
        getChildren().add(l);
        getStyleClass().add("disclaimer");
    }
}
