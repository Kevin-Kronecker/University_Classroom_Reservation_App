package it.unisa.diem.se.universityclassroomreservationapp;

import it.unisa.diem.se.universityclassroomreservationapp.controller.MainController;
import java.io.IOException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

/** Punto di ingresso dell'applicazione desktop JavaFX. */
public class MainApp extends Application {
    private AppBootstrap bootstrap;

    @Override
    public void start(Stage stage) throws Exception {
        try {
            bootstrap = new AppBootstrap();
        } catch (IOException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    ex.getMessage(), ButtonType.OK);
            alert.setTitle("Impossibile inizializzare l'archivio");
            alert.setHeaderText(null);
            alert.showAndWait();
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Main.fxml"));
        Parent root = loader.load();
        MainController controller = loader.getController();
        controller.setBootstrap(bootstrap);

        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
        stage.setTitle("University Classroom Reservation App");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();

        if (bootstrap.getArchivio().getAvvisoCaricamento() != null) {
            controller.mostraAvviso(bootstrap.getArchivio().getAvvisoCaricamento());
        }
    }

    @Override
    public void stop() {
        if (bootstrap != null) {
            try {
                bootstrap.close();
            } catch (IOException ex) {
                System.err.println("Impossibile rilasciare il blocco archivio: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) { launch(args); }
}
