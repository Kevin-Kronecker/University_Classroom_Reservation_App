package it.unisa.diem.se.universityclassroomreservationapp.model.docenti;

import it.unisa.diem.se.universityclassroomreservationapp.common.EsitoOperazione;
import java.util.List;

/** Operazioni disponibili per la gestione dei docenti. */
public interface IntGestoreDocenti {
    /** Inserisce un docente dopo aver verificato l'unicità dell'e-mail. */
    EsitoOperazione<Docente> inserisciDocente(Docente docente);
    /** Modifica nome e cognome, mantenendo invariata l'e-mail. */
    EsitoOperazione<Docente> modificaDocente(String email, String nome, String cognome);
    /** Elimina un docente solo se non è utilizzato da prenotazioni. */
    EsitoOperazione<Void> rimuoviDocente(String email);
    /** Restituisce i docenti ordinati per cognome e nome. */
    List<Docente> getDocentiOrdinati();
    /** Applica i criteri di ricerca impostati nel filtro. */
    List<Docente> cercaDocenti(FiltroDocenti filtro);
    /** Cerca un docente tramite e-mail, senza distinzione tra maiuscole e minuscole. */
    Docente getDocenteConEmail(String email);
}
