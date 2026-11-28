package my.edu.um.adwise.ui.screens;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.ui.Router;

/**
 * Log in or register. Shows the pattern every screen follows:
 * call the facade inside try, catch AdWiseException, hand it to router.showError().
 * Owner: A
 */
public class LoginView {

    public static Parent create(Router r) {
        Label title = new Label("AdWise");
        title.getStyleClass().add("title");
        Label sub = new Label("A Shariah-aware robo-advisor for students");

        TextField user = new TextField();
        user.setPromptText("Username");
        PasswordField pass = new PasswordField();
        pass.setPromptText("Password (at least 6 characters)");

        Button login = new Button("Log in");
        login.setDefaultButton(true);
        login.getStyleClass().add("primary");
        login.setOnAction(e -> {
            try {
                r.app().login(user.getText(), pass.getText());
                r.home();
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });

        Button register = new Button("Create account");
        register.setOnAction(e -> {
            try {
                r.app().register(user.getText(), pass.getText());
                r.home();
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });

        VBox form = new VBox(10, title, sub, user, pass, new HBox(10, login, register));
        form.setMaxWidth(360);
        form.getStyleClass().add("card");
        VBox page = new VBox(form);
        page.setAlignment(Pos.CENTER);
        return page;
    }
}
