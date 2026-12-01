package com.example.adwise_hackaton_fop_2026;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class RegisterScreen {

    public static Parent build() {
        Label title = new Label("Create Account");
        title.getStyleClass().add("page-title");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose a username");
        usernameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Choose a password");
        passwordField.setMaxWidth(250);

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm password");
        confirmField.setMaxWidth(250);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-text");

        Label successLabel = new Label();
        successLabel.getStyleClass().add("success-text");

        Button registerButton = new Button("Register");
        registerButton.setOnAction(e -> {
            errorLabel.setText("");
            successLabel.setText("");

            String user = usernameField.getText().trim();
            String pass = passwordField.getText();

            if (user.isEmpty() || pass.isEmpty()) {
                errorLabel.setText("Username and password cannot be empty.");
                return;
            }
            if (!pass.equals(confirmField.getText())) {
                errorLabel.setText("Passwords do not match.");
                return;
            }

            try {
                FakeBackend.register(user, pass);
                successLabel.setText("Account created! You can now log in.");
                usernameField.clear();
                passwordField.clear();
                confirmField.clear();
            } catch (DuplicateUserException ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        Button backButton = new Button("Back to Login");
        backButton.setOnAction(e -> SceneManager.show(LoginScreen.build()));

        VBox box = new VBox(12, title, usernameField, passwordField, confirmField,
                registerButton, errorLabel, successLabel, backButton);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}