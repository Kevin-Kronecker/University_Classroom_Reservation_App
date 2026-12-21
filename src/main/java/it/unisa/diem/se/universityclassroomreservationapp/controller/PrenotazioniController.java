package it.unisa.diem.se.universityclassroomreservationapp.controller;

import it.unisa.diem.se.universityclassroomreservationapp.AppBootstrap;
import it.unisa.diem.se.universityclassroomreservationapp.common.Orari;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.FiltroPrenotazioni;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.IntGestorePrenotazioni;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.Prenotazione;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.SimpleStringProperty;

/** Controller della schermata per consultare e registrare le prenotazioni. */
public class PrenotazioniController implements ControllerAware {
    private IntGestorePrenotazioni gestore;

    @FXML private TableView<Prenotazione> tabella;
    @FXML private TableColumn<Prenotazione, String> data;
    @FXML private TableColumn<Prenotazione, String> orario;
    @FXML private TableColumn<Prenotazione, String> aula;
    @FXML private TableColumn<Prenotazione, String> docente;
    @FXML private TableColumn<Prenotazione, String> tipo;
    @FXML private TableColumn<Prenotazione, String> denominazione;
    @FXML private TextField fAula;
    @FXML private TextField fDocente;
    @FXML private TextField aulaIn;
    @FXML private TextField docenteIn;
    @FXML private TextField denIn;
    @FXML private TextField oraIn;
    @FXML private TextField oraFine;
    @FXML private DatePicker dataIn;
    @FXML private DatePicker dataFine;
    @FXML private ComboBox<TipoAttivita> tipoIn;
    @FXML private CheckBox ricorrente;
    @FXML private Label disponibilita;
    @FXML private ListView<Aula> auleDisponibili;

    @FXML
    private void initialize() {
        data.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getData().toString()));
        orario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getOraInizio() + " - " + c.getValue().getOraFine()));
        aula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAula().getCodice()));
        docente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDocente().getEmail()));
        tipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoAttivita().name()));
        denominazione.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDenominazione()));
        tipoIn.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        tipoIn.setValue(TipoAttivita.LEZIONE);
        dataFine.setDisable(true);
        ricorrente.selectedProperty().addListener((osservazione, precedente, selezionato) -> dataFine.setDisable(!selezionato));
        auleDisponibili.setCellFactory(elenco -> new ListCell<Aula>() {
            @Override
            protected void updateItem(Aula elemento, boolean vuoto) {
                super.updateItem(elemento, vuoto);
                setText(vuoto || elemento == null ? null : elemento.toString());
            }
        });
        auleDisponibili.getSelectionModel().selectedItemProperty().addListener((osservazione, precedente, selezionata) -> {
            if (selezionata != null) aulaIn.setText(selezionata.getCodice());
        });
    }

    @Override
    public void setBootstrap(AppBootstrap bootstrap) {
        gestore = bootstrap.getPrenotazioni();
        aggiorna();
    }

    private void aggiorna() {
        if (gestore != null) {
            tabella.setItems(FXCollections.observableArrayList(
                    gestore.filtraPrenotazioni(new FiltroPrenotazioni(fAula.getText(), fDocente.getText()))));
        }
    }

    @FXML private void cerca() { aggiorna(); }

    @FXML
    private void disponibilita() {
        try {
            LocalDate dataSelezionata = dataIn.getValue();
            if (dataSelezionata == null) {
                throw new IllegalArgumentException("Data: selezionare il giorno della prenotazione.");
            }
            LocalTime inizio = Orari.parse(oraIn.getText().trim());
            LocalTime fine = Orari.parse(oraFine.getText().trim());
            if (!inizio.isBefore(fine)) {
                throw new IllegalArgumentException("Ora fine: deve essere successiva all'ora di inizio.");
            }
            List<Aula> libere = gestore.trovaAuleLibere(dataSelezionata, inizio, fine);
            auleDisponibili.setItems(FXCollections.observableArrayList(libere));
            disponibilita.setText(libere.isEmpty() ? "Nessuna aula disponibile." : libere.size() + " aula/e disponibile/i. Selezionare dall'elenco.");
        } catch (IllegalArgumentException ex) {
            DialogController.avvisa("Ricerca disponibilità", ex.getMessage());
            auleDisponibili.getItems().clear();
            disponibilita.setText("Dati non validi.");
        }
    }

    @FXML
    private void salva() {
        try {
            LocalDate inizio = dataIn.getValue();
            if (inizio == null) throw new IllegalArgumentException("Data inizio: selezionare una data.");
            LocalTime oraInizio = Orari.parse(oraIn.getText().trim());
            LocalTime oraTermine = Orari.parse(oraFine.getText().trim());
            if (!oraInizio.isBefore(oraTermine)) throw new IllegalArgumentException("Ora fine: deve essere successiva all'ora di inizio.");
            if (aulaIn.getText().trim().isEmpty()) throw new IllegalArgumentException("Codice aula: campo obbligatorio.");
            if (docenteIn.getText().trim().isEmpty()) throw new IllegalArgumentException("E-mail docente: campo obbligatorio.");
            if (denIn.getText().trim().isEmpty()) throw new IllegalArgumentException("Denominazione: campo obbligatorio.");
            if (tipoIn.getValue() == null) throw new IllegalArgumentException("Tipo attività: selezionare un valore.");

            if (ricorrente.isSelected()) {
                LocalDate termine = dataFine.getValue();
                if (termine == null) throw new IllegalArgumentException("Data termine: selezionare una data.");
                if (termine.isBefore(inizio)) throw new IllegalArgumentException("Data termine: non può precedere la data iniziale.");
                long numeroOccorrenze = ChronoUnit.DAYS.between(inizio, termine) / 7 + 1;
                String riepilogo = "Registrare " + numeroOccorrenze + " occorrenza/e settimanale/i?\n"
                        + "Aula: " + aulaIn.getText().trim() + "\nDocente: " + docenteIn.getText().trim()
                        + "\nDate: " + inizio + " - " + termine + "\nOrario: " + oraInizio + " - " + oraTermine;
                if (!DialogController.conferma("Conferma serie ricorrente", riepilogo)) return;
                var esito = gestore.inserisciSerie(aulaIn.getText(), docenteIn.getText(), tipoIn.getValue(),
                        denIn.getText(), inizio, termine, oraInizio, oraTermine);
                DialogController.mostraEsito("Registrazione serie", esito);
            } else {
                String riepilogo = "Registrare la prenotazione?\nAula: " + aulaIn.getText().trim()
                        + "\nDocente: " + docenteIn.getText().trim() + "\nData: " + inizio
                        + "\nOrario: " + oraInizio + " - " + oraTermine;
                if (!DialogController.conferma("Conferma prenotazione", riepilogo)) return;
                var esito = gestore.inserisciSingola(aulaIn.getText(), docenteIn.getText(), tipoIn.getValue(),
                        denIn.getText(), inizio, oraInizio, oraTermine);
                DialogController.mostraEsito("Registrazione prenotazione", esito);
            }
            aggiorna();
        } catch (IllegalArgumentException ex) {
            DialogController.avvisa("Dati non validi", ex.getMessage());
        }
    }

    @FXML
    private void elimina() {
        Prenotazione selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            DialogController.avvisa("Cancellazione prenotazione", "Selezionare una prenotazione dalla tabella.");
            return;
        }
        if (DialogController.conferma("Conferma cancellazione", "Eliminare soltanto l'occorrenza selezionata?")) {
            DialogController.mostraEsito("Cancellazione prenotazione", gestore.cancellaSingola(selezionata.getId()));
            aggiorna();
        }
    }

    @FXML
    private void eliminaFuture() {
        Prenotazione selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null || selezionata.getSerieId() == null) {
            DialogController.avvisa("Cancellazione serie", "Selezionare un'occorrenza appartenente a una serie ricorrente.");
            return;
        }
        String messaggio = "Eliminare l'occorrenza selezionata e tutte quelle successive (data inclusa)?";
        if (DialogController.conferma("Conferma cancellazione serie", messaggio)) {
            DialogController.mostraEsito("Cancellazione serie", gestore.cancellaOccorrenzeFuture(
                    selezionata.getSerieId(), selezionata.getData()));
            aggiorna();
        }
    }
}
