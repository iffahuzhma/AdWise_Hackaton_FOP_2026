package my.edu.um.adwise;

import javafx.application.Application;
import my.edu.um.adwise.ui.FxApp;

/**
 * Entry point. Launching FxApp from a separate class avoids the
 * "JavaFX runtime components are missing" error.
 * Run with:  mvn javafx:run
 */
public class Main {
    public static void main(String[] args) {
        Application.launch(FxApp.class, args);
    }
}
