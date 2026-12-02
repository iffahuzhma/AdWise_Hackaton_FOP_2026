package my.edu.um.adwise.ui.screens;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.ui.widgets.PieChartCanvas;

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

    /** A bold label for section headings. */
    public static Label section(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-title");
        return l;
    }

    /** A small grey note. */
    public static Label note(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("note-text");
        l.setWrapText(true);
        return l;
    }

    /** A table laid out on a GridPane: header row first, then add rows with row(). */
    public static GridPane grid(String... headers) {
        GridPane g = new GridPane();
        g.setHgap(28);
        g.setVgap(8);
        g.getStyleClass().add("card");
        for (int c = 0; c < headers.length; c++) {
            Label h = new Label(headers[c]);
            h.getStyleClass().add("table-head");
            g.add(h, c, 0);
        }
        return g;
    }

    /** Adds one row of cells to a grid() table. Row 1 is the first under the header. */
    public static void row(GridPane g, int row, Node... cells) {
        for (int c = 0; c < cells.length; c++) g.add(cells[c], c, row);
    }

    /** Pie of values drawn on a Canvas, with a legend of "label  xx%". */
    public static PieChartCanvas pie(String[] labels, double[] values, int n) {
        PieChartCanvas pie = new PieChartCanvas(440, 240);
        pie.setData(values, labels, n);
        return pie;
    }

    public static String pct(double x) {
        return String.format("%.1f%%", x * 100);
    }

    public static String money(double x) {
        return String.format("RM %,.2f", x);
    }
}
