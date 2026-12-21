package it.unisa.diem.se.universityclassroomreservationapp.controller;

import it.unisa.diem.se.universityclassroomreservationapp.common.EsitoOperazione;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Piccole funzioni comuni per i messaggi e le conferme della GUI. */
public final class DialogController {
    private DialogController() { }

    public static void informa(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, messaggio, ButtonType.OK);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void avvisa(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.WARNING, messaggio, ButtonType.OK);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void mostraEsito(String titolo, EsitoOperazione<?> esito) {
        if (esito == null) {
            avvisa(titolo, "L'operazione non ha restituito un risultato.");
        } else if (esito.isSuccesso()) {
            informa(titolo, esito.getMessaggio());
        } else {
            avvisa(titolo, esito.getMessaggio());
        }
    }

    public static boolean conferma(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, messaggio, ButtonType.YES, ButtonType.NO);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
