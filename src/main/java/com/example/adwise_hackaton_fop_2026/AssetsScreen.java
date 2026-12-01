package com.example.adwise_hackaton_fop_2026;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

public class AssetsScreen {

    public static Parent build(String username) {
        Label title = new Label("Browse Assets");
        title.getStyleClass().add("page-title");

        TableView<FakeAsset> table = new TableView<>();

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

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> SceneManager.show(DashboardScreen.build(username)));

        VBox box = new VBox(15, title, table, backButton);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        return box;
    }
}