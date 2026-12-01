package com.example.adwise_hackaton_fop_2026;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginScreen {

    public static Parent build() {
        Label title = new Label("Adwise Login");
        title.getStyleClass().add("page-title");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(250);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-text");

        Button loginButton = new Button("Login");
        loginButton.setOnAction(e -> {
            try {
                String name = FakeBackend.login(
                        usernameField.getText(), passwordField.getText());
                SceneManager.show(DashboardScreen.build(name));
            } catch (InvalidLoginException ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        Button registerButton = new Button("Register new account");
        registerButton.setOnAction(e -> SceneManager.show(RegisterScreen.build()));

        VBox box = new VBox(12, title, usernameField, passwordField,
                loginButton, registerButton, errorLabel);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}