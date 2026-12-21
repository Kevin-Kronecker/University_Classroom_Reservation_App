package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import java.io.IOException;

/** Contratto per la lettura e la scrittura dell'archivio locale. */
public interface ArchivioRepository {
    /** Carica e valida l'archivio; segnala con IOException dati assenti o incoerenti. */
    ArchivioSnapshot carica() throws IOException;
    /** Salva lo snapshot completo su archivio. */
    void salva(ArchivioSnapshot snapshot) throws IOException;
    /** Indica se il file di archivio esiste. */
    boolean esiste();
}
