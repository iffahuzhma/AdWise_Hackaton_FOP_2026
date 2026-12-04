package my.edu.um.adwise.ui.widgets;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * A number that counts to its value instead of just appearing.
 *
 * Each number has a name (its key, e.g. "dashboard.wealth"). The last value
 * shown under that name is remembered, so when the screen is drawn again after
 * a change (new prices, a rebalance), the number counts from the old value to
 * the new one and flashes green with an up arrow, or red with a down arrow.
 * The first time a number is shown it counts up from zero.
 * Owner: A
 */
public class CountingLabel extends Label {

    /** Turns a number into its text, e.g. 12.9 into "RM 12.90". */
    public interface Format {
        String text(double value);
    }

    public static final Duration COUNT_TIME = Duration.millis(700);
    public static final Duration FLASH_TIME = Duration.millis(2500);

    // the last value shown under each key: two plain arrays, not a map
    private static String[] keys = new String[128];
    private static double[] lastValues = new double[128];
    private static int keyCount = 0;

    private final DoubleProperty shown = new SimpleDoubleProperty();

    /**
     * key names the number, so its last value can be found next time; null means
     * "always count up from zero" (used in the investment guide).
     */
    public CountingLabel(String key, double value, Format format) {
        Double previous = key == null ? null : lastValue(key);
        double from = previous == null ? 0 : previous;
        shown.addListener((obs, old, now) -> setText(format.text(now.doubleValue())));
        shown.set(from);
        setText(format.text(from));
        if (key != null) remember(key, value);

        // count from the old value to the new one, slowing down at the end
        Timeline count = new Timeline(new KeyFrame(COUNT_TIME,
                new KeyValue(shown, value, javafx.animation.Interpolator.EASE_OUT)));
        count.setOnFinished(e -> setText(format.text(value)));   // exactly the real value at the end

        // flash green or red, with an arrow, if it changed since it was last shown
        if (previous != null && Math.abs(value - previous) > 1e-9) {
            boolean up = value > previous;
            getStyleClass().add(up ? "number-up" : "number-down");
            setGraphic(arrow(up));
            PauseTransition calm = new PauseTransition(FLASH_TIME);
            calm.setOnFinished(e -> {
                getStyleClass().removeAll("number-up", "number-down");
                setGraphic(null);
            });
            calm.play();
        }
        count.play();
    }

    private static Label arrow(boolean up) {
        Label a = new Label(up ? "▲" : "▼");          // ▲ or ▼
        a.getStyleClass().add(up ? "number-up" : "number-down");
        return a;
    }

    // ---------------- remembering the last value of each number ----------------

    private static Double lastValue(String key) {
        for (int i = 0; i < keyCount; i++) if (keys[i].equals(key)) return lastValues[i];
        return null;
    }

    private static void remember(String key, double value) {
        for (int i = 0; i < keyCount; i++) {
            if (keys[i].equals(key)) {
                lastValues[i] = value;
                return;
            }
        }
        if (keyCount == keys.length) {                 // full: grow both arrays by hand
            String[] biggerKeys = new String[keys.length * 2];
            double[] biggerValues = new double[keys.length * 2];
            for (int i = 0; i < keyCount; i++) {
                biggerKeys[i] = keys[i];
                biggerValues[i] = lastValues[i];
            }
            keys = biggerKeys;
            lastValues = biggerValues;
        }
        keys[keyCount] = key;
        lastValues[keyCount] = value;
        keyCount++;
    }

    /** Forgets every number, so the next user's figures count up from zero. */
    public static void forgetAll() {
        keyCount = 0;
    }
}
