package my.edu.um.adwise.ui.widgets;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Pie chart drawn by hand on a Canvas. JavaFX's own PieChart needs an
 * ObservableList (a java.util.List), so this keeps the data in plain arrays.
 * Owner: A
 */
public class PieChartCanvas extends Canvas {
    private static final Color[] COLORS = {      // theme.css blues and yellows
        Color.web("#0F3D91"), Color.web("#F2B705"), Color.web("#3B6FC4"), Color.web("#FFD966"),
        Color.web("#6E9BE0"), Color.web("#C99700"), Color.web("#A9C3F0"), Color.web("#0A2A5E")
    };

    public PieChartCanvas(double width, double height) {
        super(width, height);
    }

    /** values need not sum to 1; each slice is values[i] / total. */
    public void setData(double[] values, String[] labels, int n) {
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        double total = 0;
        for (int i = 0; i < n; i++) total += values[i];
        if (total <= 0) return;

        double size = Math.min(getHeight(), getWidth() * 0.5) - 10;
        double start = 90;
        for (int i = 0; i < n; i++) {
            double sweep = 360 * values[i] / total;
            g.setFill(COLORS[i % COLORS.length]);
            g.fillArc(5, 5, size, size, start, -sweep, ArcType.ROUND);
            start -= sweep;
        }

        Font font = Font.font(13);
        g.setFont(font);
        double x = size + 30;
        double room = getWidth() - x - 22;           // space left for the legend text
        for (int i = 0; i < n; i++) {
            double y = 20 + i * 24;
            g.setFill(COLORS[i % COLORS.length]);
            g.fillRect(x, y - 11, 14, 14);
            g.setFill(Color.web("#1F2A37"));
            String pct = "  " + Math.round(100 * values[i] / total) + "%";
            g.fillText(fit(labels[i], pct, font, room) + pct, x + 22, y);
        }
    }

    /** Shortens a long name with "..." until the name and its percentage fit in the room. */
    private static String fit(String name, String pct, Font font, double room) {
        String s = name;
        while (s.length() > 4 && width(s + pct, font) > room) {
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
