package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import it.unisa.diem.se.universityclassroomreservationapp.common.Orari;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Rappresenta una singola prenotazione o un'occorrenza di una serie. */
public class Prenotazione {
    private final UUID id;
    private final UUID serieId;
    private final Aula aula;
    private final Docente docente;
    private final TipoAttivita tipoAttivita;
    private final String denominazione;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;

    /** Crea una prenotazione verificando i dati e l’intervallo orario. */
    public Prenotazione(UUID id, UUID serieId, Aula aula, Docente docente, TipoAttivita tipo,
                        String denominazione, LocalDate data, LocalTime inizio, LocalTime fine) {
        if (id == null || aula == null || docente == null || tipo == null) {
            throw new IllegalArgumentException("Prenotazione: aula, docente, tipo e identificativo sono obbligatori.");
        }
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new IllegalArgumentException("Denominazione: campo obbligatorio.");
        }
        if (data == null) {
            throw new IllegalArgumentException("Data: campo obbligatorio.");
        }
        if (!Orari.valido(inizio) || !Orari.valido(fine)) {
            throw new IllegalArgumentException("Orario: utilizzare valori con precisione al minuto (HH:mm).");
        }
        if (!inizio.isBefore(fine)) {
            throw new IllegalArgumentException("Ora fine: deve essere successiva all'ora di inizio.");
        }
        this.id = id;
        this.serieId = serieId;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipo;
        this.denominazione = denominazione.trim();
        this.data = data;
        this.oraInizio = inizio;
        this.oraFine = fine;
    }

    /** Restituisce l’identificativo della prenotazione. */
    public UUID getId() { return id; }
    /** Restituisce l’identificativo della serie, oppure {@code null} per una prenotazione singola. */
    public UUID getSerieId() { return serieId; }
    /** Restituisce l’aula prenotata. */
    public Aula getAula() { return aula; }
    /** Restituisce il docente associato. */
    public Docente getDocente() { return docente; }
    /** Restituisce il tipo di attività. */
    public TipoAttivita getTipoAttivita() { return tipoAttivita; }
    /** Restituisce la denominazione dell’attività. */
    public String getDenominazione() { return denominazione; }
    /** Restituisce la data della prenotazione. */
    public LocalDate getData() { return data; }
    /** Restituisce l’ora di inizio. */
    public LocalTime getOraInizio() { return oraInizio; }
    /** Restituisce l’ora di fine. */
    public LocalTime getOraFine() { return oraFine; }

    /** Verifica la sovrapposizione tra due intervalli semiaperti [inizio, fine). */
    public boolean siSovrappone(LocalTime inizio, LocalTime fine) {
        return oraInizio.isBefore(fine) && inizio.isBefore(oraFine);
    }

    /** Copia la prenotazione sostituendo i riferimenti aggiornati ad aula e docente. */
    public Prenotazione conRiferimenti(Aula nuovaAula, Docente nuovoDocente) {
        return new Prenotazione(id, serieId, nuovaAula, nuovoDocente, tipoAttivita,
                denominazione, data, oraInizio, oraFine);
    }
}
