package my.edu.um.adwise.ui;

import javafx.application.Application;
import javafx.stage.Stage;
import my.edu.um.adwise.AdWiseApp;
import my.edu.um.adwise.model.user.Screen;

/** Creates the backend once, then hands it to the router. Owner: A */
public class FxApp extends Application {

    @Override
    public void start(Stage stage) {
        AdWiseApp app = new AdWiseApp("data");   // run from the project folder
        app.start();
        Router router = new Router(stage, app);
        router.show(Screen.LOGIN);
        stage.setTitle("AdWise");
        stage.show();
    }
}
