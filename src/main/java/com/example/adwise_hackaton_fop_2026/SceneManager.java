package com.example.adwise_hackaton_fop_2026;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class SceneManager {
    private static Stage stage;

    public static void init(Stage s) {
        stage = s;
    }

    public static void show(Parent root) {
        Scene scene = new Scene(Ui.frame(root), 960, 640);

        URL css = SceneManager.class.getResource("style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.out.println("style.css not found. Check its folder.");
        }

        stage.setScene(scene);
    }
}