package my.edu.um.adwise.ui.screens;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/** Shared layout helpers so every screen looks the same. Owner: A */
public class Screens {

    /** A titled, scrollable page. */
    public static Parent page(String title, Node... content) {
        Label t = new Label(title);
        t.getStyleClass().add("title");
        VBox box = new VBox(16);
        box.getStyleClass().add("page");
        box.getChildren().add(t);
        for (int i = 0; i < content.length; i++) box.getChildren().add(content[i]);
        ScrollPane sp = new ScrollPane(box);
        sp.setFitToWidth(true);
        return sp;
    }

    /** Placeholder until the screen is built: lists what it must do. */
    public static Parent todo(String title, String todo) {
        Label l = new Label("TODO(A)\n" + todo);
        l.getStyleClass().add("todo");
        l.setWrapText(true);
        return page(title, l);
    }
}
