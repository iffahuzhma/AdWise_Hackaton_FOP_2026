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
    // theme.css colours, dark and light in turn so neighbouring slices stand apart
    private static final Color[] COLORS = {
        Color.web("#0B2545"), Color.web("#F2D35B"), Color.web("#111111"), Color.web("#FFF3B0"),
        Color.web("#3E5C82"), Color.web("#D9B84A"), Color.web("#8A94A6"), Color.web("#163A66")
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
            g.setStroke(Color.WHITE);                  // a white line between slices
            g.setLineWidth(2);
            g.strokeArc(5, 5, size, size, start, -sweep, ArcType.ROUND);
            start -= sweep;
        }
        g.setStroke(Color.web("#C9CFD8"));             // a thin edge, so pale slices show on white
        g.setLineWidth(1);
        g.strokeOval(5, 5, size, size);

        // rows are 24 px apart, closer together if there are many holdings, so all of them fit
        double rowHeight = Math.min(24, (getHeight() - 10) / n);
        Font font = Font.font(rowHeight < 20 ? 12 : 13);
        g.setFont(font);
        double x = size + 30;
        double room = getWidth() - x - 22;           // space left for the legend text
        double box = Math.min(14, rowHeight - 4);    // the colour square beside each name
        for (int i = 0; i < n; i++) {
            double y = 16 + i * rowHeight;
            g.setFill(COLORS[i % COLORS.length]);
            g.fillRect(x, y - box + 3, box, box);
            g.setStroke(Color.web("#8A94A6"));
            g.strokeRect(x, y - box + 3, box, box);
            g.setFill(Color.web("#111111"));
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
