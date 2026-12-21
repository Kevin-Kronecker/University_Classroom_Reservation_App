package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import java.io.IOException;
import java.util.function.UnaryOperator;

/** Contratto per il caricamento e l'aggiornamento dello stato dell'archivio. */
public interface IntGestoreArchivio {
    /** Carica l'archivio; in caso di errore prepara uno stato vuoto e registra un avviso. */
    void caricaArchivio();
    /** Restituisce lo snapshot attualmente presente in memoria. */
    ArchivioSnapshot leggiSnapshot();
    /** Applica una modifica e salva prima di confermare il nuovo stato in memoria. */
    void eseguiTransazione(UnaryOperator<ArchivioSnapshot> modifica) throws IOException;
}
