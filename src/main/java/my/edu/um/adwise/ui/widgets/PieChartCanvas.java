package my.edu.um.adwise.ui.widgets;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;

/**
 * Pie chart drawn by hand on a Canvas. JavaFX's own PieChart needs an
 * ObservableList (a java.util.List), so this keeps the data in plain arrays.
 * Owner: A
 */
public class PieChartCanvas extends Canvas {
    private static final Color[] COLORS = {
        Color.web("#1f4e79"), Color.web("#2e8b57"), Color.web("#d98e04"), Color.web("#8e3b46"),
        Color.web("#5b6ee1"), Color.web("#3c9d9b"), Color.web("#a05195"), Color.web("#7a7a72")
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

        g.setFont(Font.font(14));
        double x = size + 30;
        for (int i = 0; i < n; i++) {
            double y = 20 + i * 24;
            g.setFill(COLORS[i % COLORS.length]);
            g.fillRect(x, y - 11, 14, 14);
            g.setFill(Color.web("#222"));
            g.fillText(labels[i] + "  " + Math.round(100 * values[i] / total) + "%", x + 22, y);
        }
    }
}
