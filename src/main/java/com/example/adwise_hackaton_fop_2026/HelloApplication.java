package com.example.adwise_hackaton_fop_2026;

import javafx.application.Application;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Adwise");
        SceneManager.init(stage);
        SceneManager.show(LoginScreen.build());
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}