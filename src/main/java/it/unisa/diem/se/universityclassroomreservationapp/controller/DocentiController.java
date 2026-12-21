package it.unisa.diem.se.universityclassroomreservationapp.controller;

import it.unisa.diem.se.universityclassroomreservationapp.AppBootstrap;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.FiltroDocenti;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.IntGestoreDocenti;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/** Controller della schermata di gestione dei docenti. */
public class DocentiController implements ControllerAware {
    private IntGestoreDocenti gestore;

    @FXML private TableView<Docente> tabella;
    @FXML private TableColumn<Docente, String> email;
    @FXML private TableColumn<Docente, String> nome;
    @FXML private TableColumn<Docente, String> cognome;
    @FXML private TextField fCognome;
    @FXML private TextField fEmail;
    @FXML private TextField emailIn;
    @FXML private TextField nomeIn;
    @FXML private TextField cognomeIn;

    @FXML
    private void initialize() {
        email.setCellValueFactory(new PropertyValueFactory<>("email"));
        nome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        cognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        tabella.getSelectionModel().selectedItemProperty().addListener((osservazione, precedente, selezionato) -> {
            if (selezionato != null) {
                emailIn.setText(selezionato.getEmail());
                nomeIn.setText(selezionato.getNome());
                cognomeIn.setText(selezionato.getCognome());
                emailIn.setDisable(true);
            }
        });
    }

    @Override
    public void setBootstrap(AppBootstrap bootstrap) {
        gestore = bootstrap.getDocenti();
        aggiorna();
    }

    private void aggiorna() {
        if (gestore != null) {
            tabella.setItems(FXCollections.observableArrayList(
                    gestore.cercaDocenti(new FiltroDocenti(fCognome.getText(), fEmail.getText()))));
        }
    }

    @FXML private void cerca() { aggiorna(); }

    @FXML
    private void aggiungi() {
        try {
            Docente docente = new Docente(emailIn.getText(), nomeIn.getText(), cognomeIn.getText());
            var esito = gestore.inserisciDocente(docente);
            DialogController.mostraEsito("Inserimento docente", esito);
            if (esito.isSuccesso()) pulisci();
            aggiorna();
        } catch (IllegalArgumentException ex) {
            DialogController.avvisa("Dati non validi", ex.getMessage());
        }
    }

    @FXML
    private void modifica() {
        Docente selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            DialogController.avvisa("Modifica docente", "Selezionare un docente dalla tabella.");
            return;
        }
        var esito = gestore.modificaDocente(selezionato.getEmail(), nomeIn.getText(), cognomeIn.getText());
        DialogController.mostraEsito("Modifica docente", esito);
        if (esito.isSuccesso()) pulisci();
        aggiorna();
    }

    @FXML
    private void elimina() {
        Docente selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            DialogController.avvisa("Eliminazione docente", "Selezionare un docente dalla tabella.");
            return;
        }
        if (DialogController.conferma("Conferma eliminazione", "Eliminare il docente " + selezionato.getEmail() + "?")) {
            DialogController.mostraEsito("Eliminazione docente", gestore.rimuoviDocente(selezionato.getEmail()));
            aggiorna();
            pulisci();
        }
    }

    @FXML private void nuovo() { pulisci(); }

    private void pulisci() {
        tabella.getSelectionModel().clearSelection();
        emailIn.clear(); nomeIn.clear(); cognomeIn.clear();
        emailIn.setDisable(false);
    }
}
