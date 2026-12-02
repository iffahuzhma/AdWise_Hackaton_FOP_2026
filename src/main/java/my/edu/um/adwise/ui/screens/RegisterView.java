package my.edu.um.adwise.ui.screens;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/** Create an account, then go straight to the dashboard. Owner: A */
public class RegisterView {

    public static Parent create(Router r) {
        Label title = new Label("Create Account");
        title.getStyleClass().add("title");

        TextField user = new TextField();
        user.setPromptText("e.g. aisyah");
        PasswordField pass = new PasswordField();
        pass.setPromptText("At least 6 characters");
        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Type it again");

        Label error = new Label();
        error.getStyleClass().add("error-text");
        error.managedProperty().bind(error.textProperty().isNotEmpty());   // no gap when empty

        Button register = Screens.primary("Create account");
        register.setDefaultButton(true);
        register.setMaxWidth(Double.MAX_VALUE);
        register.setOnAction(e -> {
            error.setText("");
            if (!pass.getText().equals(confirm.getText())) {   // screen-only check
                error.setText("Passwords do not match.");
                return;
            }
            try {
                r.app().register(user.getText().trim(), pass.getText());
                r.showInfo("Account created. Take the risk quiz to get started.");
                r.home();
            } catch (AdWiseException ex) {                     // DuplicateUser, InvalidInput
                r.showError(ex);
            }
        });

        Button back = new Button("Back to login");
        back.setMaxWidth(Double.MAX_VALUE);
        back.setOnAction(e -> r.show(Screen.LOGIN));

        VBox form = new VBox(12, title, Screens.field("Username", user),
                Screens.field("Password", pass), Screens.field("Confirm password", confirm),
                error, register, back);
        form.setMaxWidth(340);
        form.getStyleClass().add("card");
        VBox page = new VBox(form);
        page.setAlignment(Pos.CENTER);
        return page;
    }
}
