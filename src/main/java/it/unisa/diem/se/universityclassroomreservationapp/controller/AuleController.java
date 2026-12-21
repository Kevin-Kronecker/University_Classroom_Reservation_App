package it.unisa.diem.se.universityclassroomreservationapp.controller;

import it.unisa.diem.se.universityclassroomreservationapp.AppBootstrap;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.FiltroAule;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.IntGestoreAule;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/** Controller della schermata di gestione delle aule. */
public class AuleController implements ControllerAware {
    private IntGestoreAule gestore;

    @FXML private TableView<Aula> tabella;
    @FXML private TableColumn<Aula, String> codice;
    @FXML private TableColumn<Aula, String> nome;
    @FXML private TableColumn<Aula, String> edificio;
    @FXML private TableColumn<Aula, Integer> piano;
    @FXML private TableColumn<Aula, Integer> capienza;
    @FXML private TextField fNome;
    @FXML private TextField fCodice;
    @FXML private TextField fCap;
    @FXML private TextField codiceIn;
    @FXML private TextField nomeIn;
    @FXML private TextField edificioIn;
    @FXML private TextField pianoIn;
    @FXML private TextField capienzaIn;

    @FXML
    private void initialize() {
        codice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        nome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        edificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        piano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        capienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        tabella.getSelectionModel().selectedItemProperty().addListener((osservazione, precedente, selezionata) -> {
            if (selezionata != null) {
                codiceIn.setText(selezionata.getCodice());
                nomeIn.setText(selezionata.getNome());
                edificioIn.setText(selezionata.getEdificio());
                pianoIn.setText(String.valueOf(selezionata.getPiano()));
                capienzaIn.setText(String.valueOf(selezionata.getCapienza()));
                codiceIn.setDisable(true);
            }
        });
    }

    @Override
    public void setBootstrap(AppBootstrap bootstrap) {
        gestore = bootstrap.getAule();
        aggiorna();
    }

    private void aggiorna() {
        if (gestore != null) {
            try {
                Integer minima = parseCapienza(fCap.getText());
                tabella.setItems(FXCollections.observableArrayList(
                        gestore.cercaAule(new FiltroAule(fNome.getText(), fCodice.getText(), minima))));
            } catch (IllegalArgumentException ex) {
                DialogController.avvisa("Filtro non valido", ex.getMessage());
            }
        }
    }

    private Integer parseCapienza(String valore) {
        if (valore == null || valore.trim().isEmpty()) return null;
        try {
            int capienza = Integer.parseInt(valore.trim());
            if (capienza <= 0) throw new NumberFormatException();
            return capienza;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Capienza minima: inserire un intero maggiore di zero.");
        }
    }

    @FXML private void cerca() { aggiorna(); }

    @FXML
    private void aggiungi() {
        try {
            Aula aula = new Aula(codiceIn.getText(), nomeIn.getText(), edificioIn.getText(),
                    Integer.parseInt(pianoIn.getText().trim()), Integer.parseInt(capienzaIn.getText().trim()));
            var esito = gestore.inserisciAula(aula);
            DialogController.mostraEsito("Inserimento aula", esito);
            if (esito.isSuccesso()) pulisci();
            aggiorna();
        } catch (NumberFormatException ex) {
            DialogController.avvisa("Dati non validi", "Piano e capienza devono essere numeri interi. La capienza deve essere maggiore di zero.");
        } catch (IllegalArgumentException ex) {
            DialogController.avvisa("Dati non validi", ex.getMessage());
        }
    }

    @FXML
    private void modifica() {
        Aula selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            DialogController.avvisa("Modifica aula", "Selezionare un'aula dalla tabella.");
            return;
        }
        try {
            var esito = gestore.modificaAula(selezionata.getCodice(), nomeIn.getText(), edificioIn.getText(),
                    Integer.parseInt(pianoIn.getText().trim()), Integer.parseInt(capienzaIn.getText().trim()));
            DialogController.mostraEsito("Modifica aula", esito);
            if (esito.isSuccesso()) pulisci();
            aggiorna();
        } catch (NumberFormatException ex) {
            DialogController.avvisa("Dati non validi", "Piano e capienza devono essere numeri interi. La capienza deve essere maggiore di zero.");
        }
    }

    @FXML
    private void elimina() {
        Aula selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            DialogController.avvisa("Eliminazione aula", "Selezionare un'aula dalla tabella.");
            return;
        }
        if (DialogController.conferma("Conferma eliminazione", "Eliminare l'aula " + selezionata.getCodice() + "?")) {
            DialogController.mostraEsito("Eliminazione aula", gestore.rimuoviAula(selezionata.getCodice()));
            aggiorna();
            pulisci();
        }
    }

    @FXML private void nuovo() { pulisci(); }

    private void pulisci() {
        tabella.getSelectionModel().clearSelection();
        codiceIn.clear(); nomeIn.clear(); edificioIn.clear(); pianoIn.clear(); capienzaIn.clear();
        codiceIn.setDisable(false);
    }
}
