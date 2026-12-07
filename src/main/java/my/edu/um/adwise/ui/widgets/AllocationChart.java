package my.edu.um.adwise.ui.widgets;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/**
 * How a portfolio is split: one horizontal bar per asset, as long as its
 * weight and coloured by its kind (shares, REITs, sukuk funds, money market).
 * The legend on top gives each kind's colour and total, and a dashed line
 * marks 40%, the most any one asset may hold. Drawn by hand on a Canvas, so
 * the data stays in plain arrays (no ObservableList).
 * Owner: A
 */
public class AllocationChart extends Canvas {
    // the kinds, in the order they are listed, with their colours from theme.css
    private static final String[] TYPES = { "STOCK", "REIT", "BOND", "MMF" };
    private static final String[] NAMES = { "Shares", "REITs", "Sukuk funds", "Money market" };
    private static final Color[] COLORS = {
        Color.web("#0B2545"), Color.web("#5B7DB1"), Color.web("#E0B83A"), Color.web("#FFE680")
    };
    private static final Color OUTLINE = Color.web("#B89A2E");   // so the light bars show on white
    private static final Color TEXT = Color.web("#111111");
    private static final Color GREY = Color.web("#4A5361");

    private static final double ROW = 24;        // height of each asset's row
    private static final double TOP = 40;        // room for the legend
    private static final double NAME_W = 210;    // room for the asset names
    private static final double CAP = 0.40;      // rule 4: no asset above 40%

    public AllocationChart(double width, int rows) {
        super(width, TOP + rows * ROW + 26);
    }

    /**
     * values are weights as fractions (0.25 = 25%), drawn exactly as given: while
     * weights are being typed they may not add up to 100%, and the chart says so.
     */
    public void setData(double[] values, String[] labels, String[] types, int n) {
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        g.setTextAlign(TextAlignment.LEFT);          // the last draw may have left it centred
        double total = 0;
        for (int i = 0; i < n; i++) total += Math.max(0, values[i]);
        if (total <= 0) return;

        // 1. the order of the rows: by kind, then the biggest weight first
        int[] order = new int[n];
        int count = 0;
        for (int k = 0; k < TYPES.length; k++) {
            int start = count;
            for (int i = 0; i < n; i++) if (TYPES[k].equals(types[i])) order[count++] = i;
            for (int a = start; a < count; a++)              // simple selection sort, biggest first
                for (int b = a + 1; b < count; b++)
                    if (values[order[b]] > values[order[a]]) {
                        int t = order[a]; order[a] = order[b]; order[b] = t;
                    }
        }

        // 2. the legend: each kind's colour and its share of the portfolio
        Font small = Font.font(12);
        Font bold = Font.font(null, FontWeight.BOLD, 12);
        g.setTextBaseline(VPos.CENTER);
        double x = 0;
        for (int k = 0; k < TYPES.length; k++) {
            double share = 0;
            for (int i = 0; i < n; i++) if (TYPES[k].equals(types[i])) share += Math.max(0, values[i]);
            if (share <= 0) continue;
            box(g, k, x, 10, 14, 14);
            String text = NAMES[k] + " " + Math.round(share * 100) + "%";
            g.setFill(TEXT);
            g.setFont(bold);
            g.fillText(text, x + 20, 17);
            x += 20 + width(text, bold) + 22;
        }


        // 3. one bar per asset; the scale reaches at least 40% so the cap line always shows
        double biggest = CAP;
        for (int i = 0; i < n; i++) biggest = Math.max(biggest, values[i]);
        double barRoom = getWidth() - NAME_W - 50;
        for (int r = 0; r < count; r++) {
            int i = order[r];
            double y = TOP + r * ROW;
            double share = Math.max(0, values[i]);
            int k = kindOf(types[i]);
            g.setFill(TEXT);
            g.setFont(small);
            g.setTextAlign(TextAlignment.LEFT);
            g.fillText(fit(labels[i], small, NAME_W - 10), 0, y + ROW / 2);
            double len = Math.max(2, barRoom * share / biggest);
            box(g, k, NAME_W, y + 4, len, ROW - 8);
            g.setFill(GREY);
            g.fillText(Math.round(share * 1000) / 10.0 + "%", NAME_W + len + 6, y + ROW / 2);
        }

        // 4. typed weights that do not add up: say so under the bars
        if (Math.abs(total - 1) > 0.005) {
            g.setFill(Color.web("#A61B1B"));
            g.setFont(bold);
            g.setTextAlign(TextAlignment.LEFT);
            g.fillText("These add up to " + Math.round(total * 1000) / 10.0 + "%; they must add up to 100%.",
                    0, TOP + count * ROW + 12);
        }

        // 5. the 40% line
        double capX = NAME_W + barRoom * CAP / biggest;
        g.setStroke(GREY);
        g.setLineWidth(1);
        g.setLineDashes(4, 4);
        g.strokeLine(capX, TOP - 4, capX, TOP + count * ROW);
        g.setLineDashes(null);
        g.setFill(GREY);
        g.setTextAlign(TextAlignment.CENTER);
        g.fillText("40% cap per asset", capX, TOP + count * ROW + 12);
    }

    // ---------------- helpers ----------------

    /** A filled rectangle in the kind's colour; light colours get an outline. */
    private static void box(GraphicsContext g, int k, double x, double y, double w, double h) {
        g.setFill(COLORS[k]);
        g.fillRect(x, y, w, h);
        if (k >= 2) {
            g.setStroke(OUTLINE);
            g.setLineWidth(1);
            g.strokeRect(x + 0.5, y + 0.5, w - 1, h - 1);
        }
    }

    private static int kindOf(String type) {
        for (int k = 0; k < TYPES.length; k++) if (TYPES[k].equals(type)) return k;
        return 0;
    }

    /** Shortens a long name with "..." until it fits. */
    private static String fit(String name, Font font, double room) {
        String s = name;
        while (s.length() > 4 && width(s, font) > room) {
            name = name.substring(0, name.length() - 1);
            s = name.trim() + "...";
        }
        return s;
    }

    private static double width(String s, Font font) {
        Text t = new Text(s);
        t.setFont(font);
        return t.getLayoutBounds().getWidth();
    }
}
