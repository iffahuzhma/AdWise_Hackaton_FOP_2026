package com.example.adwise_hackaton_fop_2026;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class AdminScreen {

    public static Parent build(String username) {
        Label title = new Label("Asset Manager (Admin)");
        title.getStyleClass().add("page-title");

        TableView<FakeAsset> table = new TableView<>();
        table.setPrefHeight(200);

        TableColumn<FakeAsset, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        TableColumn<FakeAsset, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        TableColumn<FakeAsset, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));
        TableColumn<FakeAsset, String> riskCol = new TableColumn<>("Risk");
        riskCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRiskLevel()));
        TableColumn<FakeAsset, String> shariahCol = new TableColumn<>("Shariah");
        shariahCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getShariah()));

        table.getColumns().add(codeCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(riskCol);
        table.getColumns().add(shariahCol);
        table.setItems(FXCollections.observableArrayList(FakeBackend.getAssets()));

        TextField codeField = new TextField();
        codeField.setPromptText("Code");
        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField pricesField = new TextField();
        pricesField.setPromptText("Prices on file");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Stock", "REIT", "Bond Fund", "Money Market");
        typeBox.setValue("Stock");

        ComboBox<String> riskBox = new ComboBox<>();
        riskBox.getItems().addAll("Low", "Medium", "High");
        riskBox.setValue("Medium");

        ComboBox<String> shariahBox = new ComboBox<>();
        shariahBox.getItems().addAll("Compliant", "Not compliant");
        shariahBox.setValue("Compliant");

        HBox row1 = new HBox(10, codeField, nameField, pricesField);
        row1.setAlignment(Pos.CENTER);
        HBox row2 = new HBox(10, typeBox, riskBox, shariahBox);
        row2.setAlignment(Pos.CENTER);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-text");

        Button addButton = new Button("Add asset");
        addButton.setOnAction(e -> {
            errorLabel.setText("");
            if (codeField.getText().isBlank() || nameField.getText().isBlank()) {
                errorLabel.setText("Code and name cannot be empty.");
                return;
            }
            try {
                FakeBackend.addAsset(codeField.getText().trim(), nameField.getText().trim(),
                        typeBox.getValue(), riskBox.getValue(), shariahBox.getValue(),
                        pricesField.getText());
                table.setItems(FXCollections.observableArrayList(FakeBackend.getAssets()));
                codeField.clear();
                nameField.clear();
                pricesField.clear();
            } catch (InsufficientDataException ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        Button removeButton = new Button("Remove selected");
        removeButton.setOnAction(e -> {
            errorLabel.setText("");
            FakeAsset selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                errorLabel.setText("Select an asset in the table first.");
                return;
            }
            FakeBackend.removeAsset(selected.getCode());
            table.setItems(FXCollections.observableArrayList(FakeBackend.getAssets()));
        });

        HBox buttons = new HBox(10, addButton, removeButton);
        buttons.setAlignment(Pos.CENTER);

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> SceneManager.show(DashboardScreen.build(username)));

        VBox box = new VBox(12, title, table, row1, row2, buttons, errorLabel, backButton);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        return box;
    }
}