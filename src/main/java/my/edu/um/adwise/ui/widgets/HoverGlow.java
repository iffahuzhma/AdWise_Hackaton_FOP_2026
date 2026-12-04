package my.edu.um.adwise.ui.widgets;

import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/**
 * A soft glow that follows the mouse across anything you can click: buttons,
 * the sidebar menu, option tiles, chips and the Shariah-only switch card.
 *
 * One mouse listener on the whole window finds the clickable thing under the
 * pointer and gives it a radial gradient centred on the pointer, drawn over its
 * normal colour. It is an inline style, so it wins over theme.css while the
 * mouse is there, and is removed as soon as the mouse leaves or presses, so
 * the theme's own colours (pressed, selected) show again.
 * Owner: A
 */
public class HoverGlow {
    private static final String WARM = "rgba(242,211,91,0.55)";    // on white and light yellow
    private static final String SOFT = "rgba(255,243,176,0.30)";   // on navy

    private Region current;          // the control that is glowing now, or null
    private String baseColor;        // its normal background colour, as CSS
    private String baseRadius;       // its corner radius, so the glow keeps the shape
    private boolean dark;            // a dark control gets the softer glow

    /** Adds the glow to every clickable control in this window. */
    public static void install(Scene scene) {
        HoverGlow glow = new HoverGlow();
        scene.addEventFilter(MouseEvent.MOUSE_MOVED, glow::moved);
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> glow.clear());   // let pressed/selected show
        scene.addEventFilter(MouseEvent.MOUSE_EXITED, e -> {
            if (e.getTarget() == scene.getRoot()) glow.clear();             // the mouse left the window
        });
    }

    private void moved(MouseEvent e) {
        Region target = clickableAround(e.getPickResult().getIntersectedNode());
        if (target != current) {
            clear();
            current = target;
        }
        if (current == null || current.isDisabled()) return;

        if (baseColor == null) remember(current);             // its colour without the glow
        Point2D p = current.sceneToLocal(e.getSceneX(), e.getSceneY());
        double radius = Math.max(45, Math.min(170, Math.max(current.getWidth(), current.getHeight()) * 0.6));
        // background layers are painted in order, first at the bottom: the normal colour, then the glow
        current.setStyle(String.format(
                "-fx-background-color: %s, radial-gradient(center %.0fpx %.0fpx, radius %.0fpx, %s, transparent);"
                + "-fx-background-radius: %s, %s;",
                baseColor, p.getX(), p.getY(), radius, dark ? SOFT : WARM, baseRadius, baseRadius));
    }

    /** Takes the glow off the control that has it. */
    private void clear() {
        if (current != null) current.setStyle("");
        current = null;
        baseColor = null;
    }

    /**
     * Notes the control's own background colour and corner radius from the theme,
     * before the glow is drawn over them.
     */
    private void remember(Region r) {
        Color c = Color.TRANSPARENT;
        CornerRadii radii = CornerRadii.EMPTY;
        Background bg = r.getBackground();
        if (bg != null && !bg.getFills().isEmpty()) {
            BackgroundFill bottom = bg.getFills().get(0);      // the bottom layer is the control's own colour
            if (bottom.getFill() instanceof Color) c = (Color) bottom.getFill();
            radii = bottom.getRadii();
        }
        baseColor = String.format("rgba(%d,%d,%d,%.2f)", (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255), c.getOpacity());
        baseRadius = String.format("%.0f", radii.getTopLeftHorizontalRadius());
        // see-through controls (the sidebar menu) sit on navy, so count them as dark
        dark = c.getOpacity() < 0.5 || c.getBrightness() < 0.5;
    }

    /**
     * The clickable control under the mouse: the nearest button, option tile or
     * switch card that contains the node it is over. The small switch inside the
     * switch card is skipped, so the whole card glows.
     */
    private static Region clickableAround(Node n) {
        while (n != null) {
            if (n instanceof Region) {
                Region r = (Region) n;
                boolean isSwitch = r.getStyleClass().contains("switch");
                if (!isSwitch && (r.getStyleClass().contains("button")
                        || r.getStyleClass().contains("option")
                        || r.getStyleClass().contains("switch-card")))
                    return r;
            }
            n = n.getParent();
        }
        return null;
    }
}
