package my.edu.um.adwise.ui.screens;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;
import my.edu.um.adwise.ui.widgets.CountingLabel;
import my.edu.um.adwise.ui.widgets.InvestmentGuide;
import my.edu.um.adwise.ui.widgets.AllocationChart;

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

    /**
     * A figure tile whose number counts to its value, flashing green or red if it
     * changed since it was last shown. key names the number (see CountingLabel).
     */
    public static VBox animatedTile(String caption, String key, double value,
                                    CountingLabel.Format format, String detail) {
        Label c = note(caption);
        CountingLabel v = new CountingLabel(key, value, format);
        v.getStyleClass().add("result-text");
        VBox box = new VBox(4, c, v);
        if (detail != null) box.getChildren().add(note(detail));
        box.getStyleClass().add("tile");
        box.setPrefWidth(170);
        box.setMinWidth(150);
        return box;
    }

    /** "ⓘ Investment guide": opens the guide to the investment types and key ideas. */
    public static Button guideButton(Router r) {
        Button b = new Button("\u24D8  Investment guide");
        b.setOnAction(e -> InvestmentGuide.show(b.getScene().getWindow(), r.app(), "STOCK"));
        return b;
    }

    /**
     * A small "What is ...?" link that opens the guide on one topic:
     * VOLATILITY, SHARPE, REBALANCE, or an asset type such as BOND.
     */
    public static Hyperlink infoLink(Router r, String text, String topic) {
        Hyperlink link = new Hyperlink("\u24D8 " + text);
        link.getStyleClass().add("info-link");
        link.setMinWidth(Region.USE_PREF_SIZE);
        link.setOnAction(e -> InvestmentGuide.show(link.getScene().getWindow(), r.app(), topic));
        return link;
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

    /**
     * A line saying where today's prices come from, with a Refresh prices button.
     * Refreshing takes a few seconds, so it runs on a background thread, then
     * shows the same screen again with the new prices.
     */
    public static HBox priceBar(Router r, Screen here) {
        Label status = note(r.app().priceStatus());
        status.setMaxWidth(560);
        Button refresh = new Button("Refresh prices");
        refresh.setOnAction(e -> {
            refresh.setDisable(true);
            refresh.setText("Refreshing...");
            Task<Integer> task = new Task<>() {
                @Override
                protected Integer call() {
                    return r.app().refreshPrices();
                }
            };
            task.setOnSucceeded(ev -> r.show(here));
            task.setOnFailed(ev -> r.show(here));
            Thread t = new Thread(task);
            t.setDaemon(true);
            t.start();
        });
        HBox bar = new HBox(12, refresh, status);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    /**
     * An asset's price now, with a short note for a table: "live 16:56" for a price
     * from today, "live 3 Dec" for an older one, "saved 4 Dec" offline, or "Nov 2026 close".
     */
    public static VBox priceCell(Asset a) {
        String note = a.priceNote();
        if (a.hasLivePrice()) {
            String when = a.getLiveWhen();                       // "4 Dec 2026, 16:56"
            int comma = when.indexOf(',');
            String day = comma > 0 ? when.substring(0, comma) : when;
            String time = comma > 0 ? when.substring(comma + 1).trim() : "";
            boolean today = day.equals(todayText());
            String what = a.isLivePriceSaved() ? "saved " : "live ";
            note = what + (today && !a.isLivePriceSaved() ? time : day.substring(0, day.lastIndexOf(' ')));
        }
        CountingLabel price = new CountingLabel("price." + a.getId(), a.currentPrice(),
                v -> String.format("RM %.4f", v));        // counts to the price; flashes if it moved
        VBox box = new VBox(2, price, note(note));
        box.setMaxWidth(150);
        return box;
    }

    /** Today in Malaysia, written like the price times: "4 Dec 2026". */
    private static String todayText() {
        String[] names = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };
        java.time.LocalDate d = java.time.LocalDate.now(java.time.ZoneOffset.ofHours(8));
        return d.getDayOfMonth() + " " + names[d.getMonthValue() - 1] + " " + d.getYear();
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

    /** A bar per asset, as long as its weight and coloured by its kind (shares, REITs, sukuk, money market). */
    public static AllocationChart allocation(Asset[] assets, double[] weights, int n) {
        AllocationChart chart = new AllocationChart(560, n);
        chart.setData(weights, names(assets, n), types(assets, n), n);
        return chart;
    }

    /** Each asset's name, for the chart's rows. */
    public static String[] names(Asset[] assets, int n) {
        String[] out = new String[n];
        for (int i = 0; i < n; i++) out[i] = assets[i].getName();
        return out;
    }

    /** Each asset's kind (STOCK, REIT, BOND, MMF), for the chart's colours. */
    public static String[] types(Asset[] assets, int n) {
        String[] out = new String[n];
        for (int i = 0; i < n; i++) out[i] = assets[i].typeCode();
        return out;
    }

    public static String pct(double x) {
        return String.format("%.1f%%", x * 100);
    }

    public static String money(double x) {
        return String.format("RM %,.2f", x);
    }
}
