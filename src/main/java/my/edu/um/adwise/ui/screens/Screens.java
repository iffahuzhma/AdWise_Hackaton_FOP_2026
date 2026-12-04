package my.edu.um.adwise.ui.screens;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.ui.Router;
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
        // a short page still fills the window, so its background does not stop halfway
        sp.viewportBoundsProperty().addListener((obs, old, now) -> box.setMinHeight(now.getHeight()));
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
        g.setHgap(20);
        g.setVgap(8);
        g.getStyleClass().add("card");
        for (int c = 0; c < headers.length; c++) {
            Label h = new Label(headers[c]);
            h.getStyleClass().add("table-head");
            h.setMinWidth(Region.USE_PREF_SIZE);          // never cut a header to "..."
            g.add(h, c, 0);
        }
        return g;
    }

    /** Adds one row of cells to a grid() table. Row 1 is the first under the header. */
    public static void row(GridPane g, int row, Node... cells) {
        for (int c = 0; c < cells.length; c++) {
            if (cells[c] instanceof Label) {
                Label l = (Label) cells[c];
                // short cells keep their full width; only wrapping text may get narrower
                if (!l.isWrapText()) l.setMinWidth(Region.USE_PREF_SIZE);
            }
            g.add(cells[c], c, row);
        }
    }

    /** A name in bold with a grey line under it, for the first column of a table. */
    public static VBox nameCell(String name, String detail, double maxWidth) {
        Label n = new Label(name);
        n.setWrapText(true);
        Label d = note(detail);
        VBox box = new VBox(2, n, d);
        box.setMaxWidth(maxWidth);
        return box;
    }

    /** A small card with a grey caption over a big number, for rows of key figures. */
    public static VBox tile(String caption, String value, String detail) {
        Label c = note(caption);
        Label v = new Label(value);
        v.getStyleClass().add("result-text");
        VBox box = new VBox(4, c, v);
        if (detail != null) box.getChildren().add(note(detail));
        box.getStyleClass().add("tile");
        box.setPrefWidth(170);
        box.setMinWidth(150);
        return box;
    }

    /** A row of tiles that wraps onto a new line when the window is narrow. */
    public static FlowPane tiles(Node... tiles) {
        return new FlowPane(14, 14, tiles);
    }

    /** "+RM 120.00" or "-RM 40.00": money with its sign, for gains and losses. */
    public static String signedMoney(double x) {
        return (x < 0 ? "-" : "+") + money(Math.abs(x));
    }

    /**
     * The Shariah-only switch, in a card the whole of which can be clicked.
     * It shows ON or OFF and what that means, saves the choice at once, then
     * runs afterChange (for example to reload the asset list), if given.
     */
    public static HBox shariahSwitch(Router r, Runnable afterChange) {
        Investor inv = (Investor) r.app().currentUser();
        CheckBox sw = new CheckBox();
        sw.getStyleClass().add("switch");
        sw.setAccessibleText("Shariah-only mode");
        sw.setSelected(inv.isShariahOnly());

        Label title = new Label("Shariah-only mode");
        title.getStyleClass().add("card-heading");
        Label state = new Label();
        Label explain = note("");
        HBox heading = new HBox(8, title, state);
        heading.setAlignment(Pos.CENTER_LEFT);
        HBox card = new HBox(14, sw, new VBox(3, heading, explain));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(620);

        Runnable paint = () -> {                 // show the current state
            boolean on = sw.isSelected();
            state.setText(on ? "ON" : "OFF");
            state.getStyleClass().setAll(on ? "badge" : "badge-off");
            explain.setText(on
                    ? "Only Shariah-compliant assets are shown, and only they can be picked."
                    : "All assets are shown; any that are not Shariah-compliant are marked.");
            card.getStyleClass().setAll("switch-card");
            if (on) card.getStyleClass().add("switch-card-on");   // highlighted while on
        };
        paint.run();

        sw.setOnAction(e -> {
            r.app().setShariahOnly(sw.isSelected());
            paint.run();
            if (afterChange != null) afterChange.run();
        });
        // a click anywhere on the card flips the switch (a click on the switch itself
        // already does, so skip those or it would flip twice)
        card.setOnMouseClicked(e -> {
            Node n = e.getPickResult().getIntersectedNode();
            while (n != null && n != sw) n = n.getParent();
            if (n == null) sw.fire();
        });
        return card;
    }

    /** Turns a check box or radio button into a full-width tile that is easy to click. */
    public static <T extends ButtonBase> T option(T control) {
        control.getStyleClass().add("option");
        control.setMaxWidth(Double.MAX_VALUE);
        control.setWrapText(true);
        return control;
    }

    /** The one main action on a screen: the yellow button. */
    public static Button primary(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("primary");
        return b;
    }

    /** A label above a form field, linked to it for screen readers. */
    public static VBox field(String label, Node input) {
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        l.setLabelFor(input);
        return new VBox(4, l, input);
    }

    /** "MODERATE" -> "Moderate" */
    public static String titleCase(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    /** Pie of values drawn on a Canvas, with a legend of "label  xx%". */
    public static PieChartCanvas pie(String[] labels, double[] values, int n) {
        PieChartCanvas pie = new PieChartCanvas(540, 240);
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
