package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import it.unisa.diem.se.universityclassroomreservationapp.common.EsitoOperazione;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/** Operazioni disponibili per la gestione delle prenotazioni. */
public interface IntGestorePrenotazioni {
    /** Restituisce le aule libere nell'intervallo indicato. */
    List<Aula> trovaAuleLibere(LocalDate data, LocalTime inizio, LocalTime fine);
    /** Registra una singola prenotazione, se aula e docente sono disponibili. */
    EsitoOperazione<Prenotazione> inserisciSingola(String aula, String docente, TipoAttivita tipo,
            String denominazione, LocalDate data, LocalTime inizio, LocalTime fine);
    /** Registra tutte le occorrenze settimanali oppure nessuna in caso di conflitto. */
    EsitoOperazione<List<Prenotazione>> inserisciSerie(String aula, String docente, TipoAttivita tipo,
            String denominazione, LocalDate inizio, LocalDate termine, LocalTime oraInizio, LocalTime oraFine);
    /** Restituisce le prenotazioni ordinate per data, orario e codice aula. */
    List<Prenotazione> getPrenotazioni();
    /** Filtra le prenotazioni per codice aula e/o e-mail docente. */
    List<Prenotazione> filtraPrenotazioni(FiltroPrenotazioni filtro);
    /** Cancella una singola prenotazione o una singola occorrenza di serie. */
    EsitoOperazione<Void> cancellaSingola(UUID id);
    /** Cancella le occorrenze della serie dalla data selezionata, inclusa. */
    EsitoOperazione<Void> cancellaOccorrenzeFuture(UUID serieId, LocalDate daData);
}
