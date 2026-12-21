package it.unisa.diem.se.universityclassroomreservationapp.controller;

import it.unisa.diem.se.universityclassroomreservationapp.AppBootstrap;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;

/** Gestisce la navigazione principale tra le schermate dell'applicazione. */
public class MainController {
    @FXML private StackPane content;
    private AppBootstrap bootstrap;

    /** Collega alla navigazione i servizi condivisi dell'applicazione. */
    public void setBootstrap(AppBootstrap bootstrap) {
        this.bootstrap = bootstrap;
        mostraHome();
    }

    /** Mostra l'avviso relativo a un archivio non leggibile all'avvio. */
    public void mostraAvviso(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.WARNING,
                "Archivio inizializzato vuoto. " + messaggio, ButtonType.OK);
        alert.setTitle("Avviso caricamento archivio");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FXML
    private void mostraHome() { carica("/view/Home.fxml"); }

    @FXML
    private void mostraAule() { carica("/view/Aule.fxml"); }

    @FXML
    private void mostraDocenti() { carica("/view/Docenti.fxml"); }

    @FXML
    private void mostraPrenotazioni() { carica("/view/Prenotazioni.fxml"); }

    private void carica(String percorso) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(percorso));
            Node vista = loader.load();
            content.getChildren().setAll(vista);
            Object controller = loader.getController();
            if (controller instanceof ControllerAware) {
                ((ControllerAware) controller).setBootstrap(bootstrap);
            }
        } catch (IOException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Impossibile caricare la schermata: " + ex.getMessage(), ButtonType.OK);
            alert.setTitle("Errore interfaccia");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }
}
