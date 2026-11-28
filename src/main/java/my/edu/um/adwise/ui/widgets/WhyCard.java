package my.edu.um.adwise.ui.widgets;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** One holding's "why" explanation. Owner: A */
public class WhyCard extends VBox {
    public WhyCard(String heading, String body) {
        super(6);
        Label h = new Label(heading);
        h.getStyleClass().add("card-heading");
        Label b = new Label(body);
        b.setWrapText(true);
        getChildren().addAll(h, b);
        getStyleClass().add("card");
    }
}
