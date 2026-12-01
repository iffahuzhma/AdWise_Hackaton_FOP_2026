package com.example.adwise_hackaton_fop_2026;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class Ui {

    public static Parent frame(Parent content) {
        Label brand = new Label("Adwise");
        brand.getStyleClass().add("brand");

        Label tagline = new Label("Shariah-aware investment simulator");
        tagline.getStyleClass().add("tagline");

        HBox header = new HBox(14, brand, tagline);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");

        BorderPane page = new BorderPane();
        page.getStyleClass().add("page");
        page.setTop(header);
        page.setCenter(content);
        return page;
    }
}