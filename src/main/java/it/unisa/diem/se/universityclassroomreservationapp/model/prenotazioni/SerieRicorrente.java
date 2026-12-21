package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import java.time.LocalDate;
import java.util.UUID;

/** Metadati di una serie di prenotazioni settimanali. */
public class SerieRicorrente {
    private final UUID id;
    private final LocalDate dataInizio;
    private final LocalDate dataTermine;

    /** Crea i metadati di una serie con data iniziale e finale incluse. */
    public SerieRicorrente(UUID id, LocalDate inizio, LocalDate termine) {
        if (id == null || inizio == null || termine == null || termine.isBefore(inizio)) {
            throw new IllegalArgumentException("Serie: identificativo o intervallo di date non valido.");
        }
        this.id = id;
        this.dataInizio = inizio;
        this.dataTermine = termine;
    }

    /** Restituisce l’identificativo della serie. */
    public UUID getId() { return id; }
    /** Restituisce la data iniziale della serie. */
    public LocalDate getDataInizio() { return dataInizio; }
    /** Restituisce la data finale della serie. */
    public LocalDate getDataTermine() { return dataTermine; }

    /** Restituisce una nuova serie con data finale ridotta. */
    public SerieRicorrente conTermine(LocalDate nuovoTermine) {
        if (nuovoTermine == null || nuovoTermine.isBefore(dataInizio) || nuovoTermine.isAfter(dataTermine)) {
            throw new IllegalArgumentException("Data termine della serie non valida.");
        }
        return new SerieRicorrente(id, dataInizio, nuovoTermine);
    }
}
