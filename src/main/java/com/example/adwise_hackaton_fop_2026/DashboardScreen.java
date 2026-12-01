package com.example.adwise_hackaton_fop_2026;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DashboardScreen {

    public static Parent build(String username) {
        Label title = new Label("Welcome, " + username + "!");
        title.getStyleClass().add("page-title");

        Button logoutButton = new Button("Log out");
        logoutButton.setOnAction(e -> SceneManager.show(LoginScreen.build()));

        if (FakeBackend.isAdmin(username)) {
            Button manageButton = new Button("Manage Assets");
            manageButton.setOnAction(e -> SceneManager.show(AdminScreen.build(username)));

            VBox adminBox = new VBox(15, title, manageButton, logoutButton);
            adminBox.setAlignment(Pos.CENTER);
            return adminBox;
        }

        String profile = FakeBackend.getRiskProfile();
        Label profileLabel = new Label(profile == null
                ? "Risk profile: not set yet"
                : "Risk profile: " + profile);

        Button quizButton = new Button("Take Risk Quiz");
        quizButton.setOnAction(e -> SceneManager.show(RiskQuizScreen.build(username)));

        Button assetsButton = new Button("Browse Assets");
        assetsButton.setOnAction(e -> SceneManager.show(AssetsScreen.build(username)));

        Button buildButton = new Button("Build Portfolio");
        buildButton.setOnAction(e -> SceneManager.show(BuildPortfolioScreen.build(username)));

        Button rebalanceButton = new Button("Rebalance");
        rebalanceButton.setOnAction(e -> SceneManager.show(RebalanceScreen.build(username)));

        VBox box = new VBox(15, title, profileLabel, quizButton,
                assetsButton, buildButton, rebalanceButton, logoutButton);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}