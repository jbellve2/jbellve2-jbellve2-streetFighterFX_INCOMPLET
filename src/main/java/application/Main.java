package application;

import controller.CPrincipal;
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Punt d'entrada de l'aplicació JavaFX del joc de lluita. Carrega la pantalla
 * principal (FPrincipal.fxml), aplica el full d'estils i arranca el joc.
 */
public class Main extends Application {

    //<editor-fold desc="GLOBAL VARIABLES">
    private static final String WINDOW_TITLE = "Street Fighter JavaFX";
    private static final String MAIN_FXML = "/fxml/FPrincipal.fxml";
    private static final String STYLESHEET = "/styles/principal.css";
    private static final int MIN_WIDTH = 1024;
    private static final int MIN_HEIGHT = 768;
    //</editor-fold>

    //<editor-fold desc="METHODS">
    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = Main.class.getResource(MAIN_FXML);
        if (fxmlUrl == null) {
            throw new IllegalStateException("FXML not found: " + MAIN_FXML);
        }
        URL stylesheetUrl = Main.class.getResource(STYLESHEET);
        if (stylesheetUrl == null) {
            throw new IllegalStateException("Stylesheet not found: " + STYLESHEET);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        CPrincipal controller = loader.getController();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(stylesheetUrl.toExternalForm());
        controller.attachScene(scene);

        stage.setTitle(WINDOW_TITLE);
        stage.setScene(scene);
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.show();

        controller.startGame();
    }

    public static void main(String[] args) {
        launch(args);
    }
    //</editor-fold>
}
