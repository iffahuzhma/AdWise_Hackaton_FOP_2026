package com.example.adwise_hackaton_fop_2026;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class RebalanceScreen {

    public static Parent build(String username) {
        Label title = new Label("Rebalance");
        title.getStyleClass().add("page-title");

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> SceneManager.show(DashboardScreen.build(username)));

        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.getChildren().add(title);

        FakePortfolio p = FakeBackend.getCurrentPortfolio();
        if (p == null) {
            box.getChildren().addAll(new Label("Build a portfolio first."), backButton);
            return box;
        }

        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(8);
        grid.setAlignment(Pos.CENTER);

        String[] headers = {"Asset", "Target", "Current", "Drift", "Status"};
        for (int c = 0; c < headers.length; c++) {
            Label h = new Label(headers[c]);
            h.getStyleClass().add("table-head");
            grid.add(h, c, 0);
        }

        int flagged = 0;
        for (int i = 0; i < p.getHoldingCount(); i++) {
            double target = p.getWeights()[i] * 100;
            double current = p.getCurrentWeights()[i] * 100;
            double drift = current - target;
            boolean needsRebalance = Math.abs(drift) > 5;
            if (needsRebalance) {
                flagged++;
            }

            Label status = new Label(needsRebalance ? "Rebalance" : "OK");
            status.getStyleClass().add(needsRebalance ? "status-bad" : "status-ok");

            grid.add(new Label(p.getHoldings()[i].getName()), 0, i + 1);
            grid.add(new Label(String.format("%.1f%%", target)), 1, i + 1);
            grid.add(new Label(String.format("%.1f%%", current)), 2, i + 1);
            grid.add(new Label(String.format("%+.1f%%", drift)), 3, i + 1);
            grid.add(status, 4, i + 1);
        }

        Label summary = new Label(flagged == 0
                ? "All holdings are within 5% of their target."
                : flagged + " holding(s) drifted more than 5% from target. Consider rebalancing.");

        Button simulateButton = new Button("Simulate market move");
        simulateButton.setOnAction(e -> {
            p.simulateMarketMove();
            SceneManager.show(RebalanceScreen.build(username));
        });

        Button rebalanceButton = new Button("Rebalance now");
        rebalanceButton.setOnAction(e -> {
            p.rebalance();
            SceneManager.show(RebalanceScreen.build(username));
        });

        HBox buttons = new HBox(10, simulateButton, rebalanceButton);
        buttons.setAlignment(Pos.CENTER);

        Label note = new Label("Educational simulator only. The market move is simulated.");
        note.getStyleClass().add("note-text");

        box.getChildren().addAll(grid, summary, buttons, note, backButton);
        return box;
    }
}