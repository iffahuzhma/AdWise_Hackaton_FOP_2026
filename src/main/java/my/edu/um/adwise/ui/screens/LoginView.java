package my.edu.um.adwise.ui.screens;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.ui.Router;

/**
 * Log in. Shows the pattern every screen follows:
 * call the facade inside try, catch AdWiseException, hand it to router.showError().
 * Owner: A
 */
public class LoginView {

    public static Parent create(Router r) {
        Label title = new Label("AdWise Login");
        title.getStyleClass().add("title");
        Label sub = new Label("A Shariah-aware robo-advisor for students");

        TextField user = new TextField();
        user.setPromptText("Username");
        PasswordField pass = new PasswordField();
        pass.setPromptText("Password");

        Button login = Screens.primary("Log in");
        login.setDefaultButton(true);
        login.setMaxWidth(Double.MAX_VALUE);
        login.setOnAction(e -> {
            try {
                r.app().login(user.getText().trim(), pass.getText());
                r.home();
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });

        Button register = new Button("Register new account");
        register.setMaxWidth(Double.MAX_VALUE);
        register.setOnAction(e -> r.showRegister());

        VBox form = new VBox(12, title, sub,
                Screens.field("Username", user), Screens.field("Password", pass), login, register);
        form.setMaxWidth(340);
        form.getStyleClass().add("card");
        VBox page = new VBox(form);
        page.setAlignment(Pos.CENTER);
        return page;
    }
}
