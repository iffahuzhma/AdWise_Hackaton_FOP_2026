package com.example.adwise_hackaton_fop_2026;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

public class RiskQuizScreen {

    public static Parent build(String username) {
        Label title = new Label("Risk Quiz");
        title.getStyleClass().add("page-title");

        ToggleGroup g1 = new ToggleGroup();
        ToggleGroup g2 = new ToggleGroup();
        ToggleGroup g3 = new ToggleGroup();

        VBox q1 = makeQuestion("1. How long can you leave your money invested?", g1,
                "Less than 1 year", "1 to 3 years", "More than 3 years");
        VBox q2 = makeQuestion("2. If your investment drops 20%, what do you do?", g2,
                "Sell everything", "Wait and see", "Buy more");
        VBox q3 = makeQuestion("3. What is your main goal?", g3,
                "Keep my money safe", "Steady growth", "Highest growth");

        Label resultLabel = new Label();
        resultLabel.getStyleClass().add("result-text");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-text");

        Button submitButton = new Button("See my result");
        submitButton.setOnAction(e -> {
            if (g1.getSelectedToggle() == null
                    || g2.getSelectedToggle() == null
                    || g3.getSelectedToggle() == null) {
                errorLabel.setText("Please answer all questions.");
                return;
            }
            errorLabel.setText("");
            int score = (Integer) g1.getSelectedToggle().getUserData()
                    + (Integer) g2.getSelectedToggle().getUserData()
                    + (Integer) g3.getSelectedToggle().getUserData();
            String profile = FakeBackend.setRiskProfile(score);
            resultLabel.setText("Your risk profile: " + profile);
        });

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> SceneManager.show(DashboardScreen.build(username)));

        VBox box = new VBox(15, title, q1, q2, q3, submitButton,
                errorLabel, resultLabel, backButton);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        return box;
    }

    private static VBox makeQuestion(String text, ToggleGroup group,
                                     String a, String b, String c) {
        RadioButton r1 = new RadioButton(a);
        r1.setToggleGroup(group);
        r1.setUserData(1);

        RadioButton r2 = new RadioButton(b);
        r2.setToggleGroup(group);
        r2.setUserData(2);

        RadioButton r3 = new RadioButton(c);
        r3.setToggleGroup(group);
        r3.setUserData(3);

        VBox box = new VBox(6, new Label(text), r1, r2, r3);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMaxWidth(400);
        return box;
    }
}