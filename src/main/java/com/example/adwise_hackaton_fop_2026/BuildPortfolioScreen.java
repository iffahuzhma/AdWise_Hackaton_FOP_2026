package com.example.adwise_hackaton_fop_2026;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class BuildPortfolioScreen {

    public static Parent build(String username) {
        Label title = new Label("Build Portfolio");
        title.getStyleClass().add("page-title");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount in RM (minimum 100)");
        amountField.setMaxWidth(250);

        CheckBox shariahBox = new CheckBox("Shariah-only mode");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-text");

        Button buildButton = new Button("Build my portfolio");
        buildButton.setOnAction(e -> {
            errorLabel.setText("");
            try {
                FakePortfolio p = FakeBackend.buildPortfolio(
                        amountField.getText(), shariahBox.isSelected());
                SceneManager.show(PortfolioScreen.build(username, p));
            } catch (InvalidAmountException ex) {
                errorLabel.setText(ex.getMessage());
            } catch (RiskProfileNotSetException ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> SceneManager.show(DashboardScreen.build(username)));

        VBox box = new VBox(12, title, amountField, shariahBox,
                buildButton, errorLabel, backButton);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        return box;
    }
}