package my.edu.um.adwise.ui.widgets;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * Line chart drawn by hand on a Canvas, for prices and values over time.
 * JavaFX's own LineChart needs an ObservableList (a java.util.List), so this
 * keeps the data in a plain array, like AllocationChart.
 * Owner: A
 */
public class LineChartCanvas extends Canvas {
    // theme.css colours: a navy line over a light-yellow area
    private static final Color LINE = Color.web("#0B2545");
    private static final Color FILL = Color.web("#FFF3B0", 0.75);
    private static final Color GRID = Color.web("#E2E5EA");
    private static final Color TEXT = Color.web("#4A5361");
    private static final Color REFERENCE = Color.web("#111111");

    // room around the plot for the axis labels
    private static final double LEFT = 78;
    private static final double RIGHT = 16;
    private static final double TOP = 14;
    private static final double BOTTOM = 28;

    public LineChartCanvas(double width, double height) {
        super(width, height);
    }

    /**
     * Draws values[0..n-1] from left to right.
     * xLabels[i] names point i (for example "Mar 2026"); a few of them are shown.
     * reference is drawn as a dashed line with its label (for example what was
     * invested); pass Double.NaN for none.
     */
    public void setData(double[] values, int n, String[] xLabels,
                        double reference, String referenceLabel) {
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        g.setFont(Font.font(12));
        if (n < 2) {
            g.setFill(TEXT);
            g.fillText("Not enough prices to draw a chart yet.", 10, getHeight() / 2);
            return;
        }

        // 1. the lowest and highest value decide the vertical scale
        double low = values[0];
        double high = values[0];
        for (int i = 1; i < n; i++) {
            if (values[i] < low) low = values[i];
            if (values[i] > high) high = values[i];
        }
        if (!Double.isNaN(reference)) {
            if (reference < low) low = reference;
            if (reference > high) high = reference;
        }
        double pad = (high - low) * 0.08;
        if (pad == 0) pad = Math.max(Math.abs(high) * 0.05, 0.01);   // a flat line
        low -= pad;
        high += pad;

        double plotW = getWidth() - LEFT - RIGHT;
        double plotH = getHeight() - TOP - BOTTOM;
        int decimals = decimalsFor(high - low);

        // 2. four horizontal grid lines with their values on the left
        g.setTextAlign(TextAlignment.RIGHT);
        for (int k = 0; k <= 4; k++) {
            double v = low + (high - low) * k / 4;
            double y = yFor(v, low, high, plotH);
            g.setStroke(GRID);
            g.setLineWidth(1);
            g.strokeLine(LEFT, y, LEFT + plotW, y);
            g.setFill(TEXT);
            g.fillText("RM " + format(v, decimals), LEFT - 8, y + 4);
        }

        // 3. up to 6 month names along the bottom; the first and last always show,
        //    lined up so they do not run off the edges
        int step = Math.max(1, (int) Math.ceil((n - 1) / 5.0));
        for (int i = 0; i < n; i += step) {
            if (i > 0 && n - 1 - i < step / 2.0) continue;   // too close to the last label
            g.setTextAlign(i == 0 ? TextAlignment.LEFT : TextAlignment.CENTER);
            g.fillText(xLabels[i], xFor(i, n, plotW), getHeight() - 8);
        }
        g.setTextAlign(TextAlignment.RIGHT);
        g.fillText(xLabels[n - 1], xFor(n - 1, n, plotW), getHeight() - 8);

        // 4. the shaded area under the line, then the line itself
        g.setFill(FILL);
        g.beginPath();
        g.moveTo(xFor(0, n, plotW), TOP + plotH);
        for (int i = 0; i < n; i++) g.lineTo(xFor(i, n, plotW), yFor(values[i], low, high, plotH));
        g.lineTo(xFor(n - 1, n, plotW), TOP + plotH);
        g.closePath();
        g.fill();

        g.setStroke(LINE);
        g.setLineWidth(2.5);
        g.beginPath();
        for (int i = 0; i < n; i++) {
            double x = xFor(i, n, plotW);
            double y = yFor(values[i], low, high, plotH);
            if (i == 0) g.moveTo(x, y); else g.lineTo(x, y);
        }
        g.stroke();

        // 5. a dot on the latest value
        double lastX = xFor(n - 1, n, plotW);
        double lastY = yFor(values[n - 1], low, high, plotH);
        g.setFill(LINE);
        g.fillOval(lastX - 4, lastY - 4, 8, 8);

        // 6. the dashed reference line, if any
        if (!Double.isNaN(reference)) {
            double y = yFor(reference, low, high, plotH);
            g.setStroke(REFERENCE);
            g.setLineWidth(1.5);
            g.setLineDashes(6, 4);
            g.strokeLine(LEFT, y, LEFT + plotW, y);
            g.setLineDashes(null);
            g.setFill(REFERENCE);
            g.setTextAlign(TextAlignment.LEFT);
            g.fillText(referenceLabel, LEFT + 6, y - 5);
        }
    }

    /** "2025-11" plus 3 months is "Feb 2026". */
    public static String monthLabel(String startMonth, int monthsLater) {
        String[] names = { "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                           "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };
        try {
            int year = Integer.parseInt(startMonth.substring(0, 4));
            int month = Integer.parseInt(startMonth.substring(5, 7)) - 1 + monthsLater;   // 0 = Jan
            return names[month % 12] + " " + (year + month / 12);
        } catch (RuntimeException e) {         // a start month we cannot read
            return "Month " + (monthsLater + 1);
        }
    }

    // ---------------- helpers ----------------

    private static double xFor(int i, int n, double plotW) {
        return LEFT + plotW * i / (n - 1);
    }

    private double yFor(double v, double low, double high, double plotH) {
        return TOP + plotH * (high - v) / (high - low);     // higher values sit higher up
    }

    /** Small ranges (a RM1 fund) need more decimals than large ones (a RM5,000 portfolio). */
    private static int decimalsFor(double range) {
        if (range < 0.5) return 3;
        if (range < 5) return 2;
        if (range < 50) return 1;     // a RM8-RM14 share needs RM 9.5, not RM 10
        return 0;
    }

    private static String format(double v, int decimals) {
        return String.format("%,." + decimals + "f", v);
    }
}
