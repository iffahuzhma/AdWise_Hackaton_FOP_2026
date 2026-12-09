package my.edu.um.adwise.ui;

import javafx.application.Platform;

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
import my.edu.um.adwise.ui.widgets.CountingLabel;
import my.edu.um.adwise.ui.widgets.DisclaimerBar;
import my.edu.um.adwise.ui.widgets.HoverGlow;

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
        HoverGlow.install(scene);            // a glow that follows the mouse over clickable things
        stage.setScene(scene);
    }

    public AdWiseApp app() { return app; }

    public void show(Screen screen) {
        User u = app.currentUser();
        if (screen == Screen.LOGIN || u == null) {
            CountingLabel.forgetAll();       // the next user's figures count up from zero
            root.setLeft(null);
            root.setCenter(LoginView.create(this));
            return;
        }
        if (!u.canAccess(screen)) screen = u.getMenu()[0];
        root.setLeft(sidebar(u, screen));
        Node page = content(screen);
        root.setCenter(page);
        // start keyboard focus on the page, not the first menu item (it looked selected)
        Platform.runLater(page::requestFocus);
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
        a.setTitle(e.getClass().getSimpleName());       // the exception's name, in the title bar
        a.setHeaderText(errorTitle(e));
        theme(a);
        a.showAndWait();
    }

    /** A plain heading for each custom exception. */
    private static String errorTitle(AdWiseException e) {
        String name = e.getClass().getSimpleName();
        if (name.equals("InvalidLoginException"))       return "Couldn't log in";
        if (name.equals("DuplicateUserException"))      return "That username is taken";
        if (name.equals("InvalidInputException"))       return "Please check what you entered";
        if (name.equals("InvalidAmountException"))      return "Please check the amount";
        if (name.equals("RiskProfileNotSetException"))  return "Take the risk quiz first";
        if (name.equals("AllocationLimitException"))    return "These weights break a rule";
        if (name.equals("RiskLimitExceededException"))  return "Too risky for your profile";
        if (name.equals("NonCompliantAssetException"))  return "Not Shariah-compliant";
        if (name.equals("InsufficientDataException"))   return "Not enough price history";
        return "Something went wrong";
    }

    public void showInfo(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message);
        a.setTitle("AdWise");
        a.setHeaderText(null);
        theme(a);
        a.showAndWait();
    }

    /** Pop-ups have their own window, so they need the theme added too. */
    private static void theme(Alert a) {
        a.getDialogPane().getStylesheets().add(FxApp.class.getResource("theme.css").toExternalForm());
        // without these, a long message is cut off with "..." instead of wrapping
        a.getDialogPane().setPrefWidth(460);
        a.getDialogPane().setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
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
            case ASK:           return AskView.create(this);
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
            case ASK:           return "Ask AdWise";
            case ASSET_MANAGER: return "Asset manager";
            case INVESTORS:     return "Investors";
            default:            return "Log in";
        }
    }
}
