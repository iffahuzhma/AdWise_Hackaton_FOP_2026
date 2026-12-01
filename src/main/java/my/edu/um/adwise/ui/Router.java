package my.edu.um.adwise.ui;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import my.edu.um.adwise.AdWiseApp;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.model.user.User;
import my.edu.um.adwise.ui.screens.*;
import my.edu.um.adwise.ui.widgets.DisclaimerBar;

/**
 * Swaps screens inside one window: disclaimer on top, sidebar on the left
 * (built from user.getMenu(), so Investor and Admin get different menus),
 * the current screen in the centre.
 * Owner: A
 */
public class Router {
    private final AdWiseApp app;
    private final BorderPane root = new BorderPane();

    public Router(Stage stage, AdWiseApp app) {
        this.app = app;
        root.setTop(new DisclaimerBar(AdWiseApp.DISCLAIMER));
        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(FxApp.class.getResource("theme.css").toExternalForm());
        stage.setScene(scene);
    }

    public AdWiseApp app() { return app; }

    public void show(Screen screen) {
        User u = app.currentUser();
        if (screen == Screen.LOGIN || u == null) {
            root.setLeft(null);
            root.setCenter(LoginView.create(this));
            return;
        }
        if (!u.canAccess(screen)) screen = u.getMenu()[0];
        root.setLeft(sidebar(u, screen));
        root.setCenter(content(screen));
    }

    /** The create-account form; not in any menu because nobody is logged in yet. */
    public void showRegister() {
        root.setLeft(null);
        root.setCenter(RegisterView.create(this));
    }

    /** First screen of the logged-in user's menu. */
    public void home() {
        show(app.currentUser().getMenu()[0]);
    }

    /** Every custom exception ends up here. */
    public void showError(AdWiseException e) {
        Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage());
        a.setHeaderText(e.getClass().getSimpleName().replace("Exception", ""));
        a.showAndWait();
    }

    public void showInfo(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private Node content(Screen s) {
        switch (s) {
            case DASHBOARD:     return DashboardView.create(this);
            case QUIZ:          return QuizView.create(this);
            case BROWSE:        return BrowseView.create(this);
            case BUILD:         return BuildView.create(this);
            case PORTFOLIO:     return PortfolioView.create(this);
            case REBALANCE:     return RebalanceView.create(this);
            case TRANSACTIONS:  return TransactionsView.create(this);
            case ASSET_MANAGER: return AssetManagerView.create(this);
            case INVESTORS:     return InvestorsView.create(this);
            default:            return LoginView.create(this);
        }
    }

    private VBox sidebar(User u, Screen active) {
        VBox box = new VBox(4);
        box.getStyleClass().add("sidebar");
        Label who = new Label(u.getUsername());
        who.getStyleClass().add("sidebar-user");
        box.getChildren().add(who);
        Screen[] menu = u.getMenu();
        for (int i = 0; i < menu.length; i++) {
            Screen s = menu[i];
            Button b = new Button(label(s));
            b.setMaxWidth(Double.MAX_VALUE);
            b.getStyleClass().add(s == active ? "nav-active" : "nav");
            b.setOnAction(e -> show(s));
            box.getChildren().add(b);
        }
        Button logout = new Button("Log out");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.getStyleClass().add("nav");
        logout.setOnAction(e -> { app.logout(); show(Screen.LOGIN); });
        box.getChildren().add(logout);
        return box;
    }

    public static String label(Screen s) {
        switch (s) {
            case DASHBOARD:     return "Dashboard";
            case QUIZ:          return "Risk quiz";
            case BROWSE:        return "Browse assets";
            case BUILD:         return "Build portfolio";
            case PORTFOLIO:     return "My portfolio";
            case REBALANCE:     return "Rebalance";
            case TRANSACTIONS:  return "Transactions";
            case ASSET_MANAGER: return "Asset manager";
            case INVESTORS:     return "Investors";
            default:            return "Log in";
        }
    }
}
