package com.example.adwise_hackaton_fop_2026;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public class PortfolioScreen {

    public static Parent build(String username, FakePortfolio p) {
        Label title = new Label("Your Portfolio");
        title.getStyleClass().add("page-title");

        Label amountLabel = new Label(
                "Total invested: RM " + String.format("%.2f", p.getAmount()));

        PieChart pie = new PieChart();
        pie.setTitle("Allocation");
        pie.setPrefHeight(320);

        for (int i = 0; i < p.getHoldingCount(); i++) {
            String name = p.getHoldings()[i].getName();
            double percent = p.getWeights()[i] * 100;
            pie.getData().add(new PieChart.Data(
                    name + " (" + String.format("%.0f", percent) + "%)", percent));
        }

        Label whyTitle = new Label("Why these assets?");
        whyTitle.getStyleClass().add("section-title");

        VBox cardsBox = new VBox(8);
        cardsBox.setAlignment(Pos.CENTER);
        cardsBox.getChildren().add(new Label("Generating explanations..."));

        String profile = FakeBackend.getRiskProfile();
        int count = p.getHoldingCount();

        Task<String[]> task = new Task<>() {
            @Override
            protected String[] call() {
                String[] results = new String[count];
                for (int i = 0; i < count; i++) {
                    results[i] = FakeExplainer.explain(
                            p.getHoldings()[i], p.getWeights()[i], profile);
                }
                return results;
            }
        };

        task.setOnSucceeded(e -> {
            cardsBox.getChildren().clear();
            String[] results = task.getValue();
            for (int i = 0; i < results.length; i++) {
                Label card = new Label(results[i]);
                card.setWrapText(true);
                card.setMaxWidth(600);
                card.setPadding(new Insets(10));
                card.getStyleClass().add("card");
                cardsBox.getChildren().add(card);
            }
        });

        new Thread(task).start();

        Label disclaimer = new Label(
                "Educational simulator only. This is not real financial advice.");
        disclaimer.getStyleClass().add("note-text");

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> SceneManager.show(DashboardScreen.build(username)));

        VBox box = new VBox(12, title, amountLabel, pie, whyTitle,
                cardsBox, disclaimer, backButton);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));

        ScrollPane scroll = new ScrollPane(box);
        scroll.setFitToWidth(true);
        return scroll;
    }
}