package it.unisa.diem.se.universityclassroomreservationapp.model.aule;

import it.unisa.diem.se.universityclassroomreservationapp.common.EsitoOperazione;
import java.util.List;

/** Operazioni disponibili per la gestione delle aule. */
public interface IntGestoreAule {
    /** Inserisce una nuova aula, verificando l'unicità del codice. */
    EsitoOperazione<Aula> inserisciAula(Aula aula);
    /** Modifica i dati descrittivi mantenendo invariato il codice dell'aula. */
    EsitoOperazione<Aula> modificaAula(String codice, String nome, String edificio, int piano, int capienza);
    /** Elimina un'aula solo se non è utilizzata da prenotazioni. */
    EsitoOperazione<Void> rimuoviAula(String codice);
    /** Restituisce tutte le aule registrate. */
    List<Aula> getAule();
    /** Applica i criteri di ricerca impostati nel filtro. */
    List<Aula> cercaAule(FiltroAule filtro);
    /** Cerca un'aula tramite il suo codice, senza distinzione tra maiuscole e minuscole. */
    Aula getAulaConCodice(String codice);
}
