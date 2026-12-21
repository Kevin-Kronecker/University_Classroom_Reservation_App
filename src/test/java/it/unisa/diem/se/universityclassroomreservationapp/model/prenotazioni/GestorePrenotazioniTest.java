package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.se.universityclassroomreservationapp.common.StatoEsito;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.GestoreAule;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.GestoreDocenti;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.GestoreArchivio;
import it.unisa.diem.se.universityclassroomreservationapp.support.RepositoryMemoria;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GestorePrenotazioniTest {
    private GestoreArchivio archivio;
    private GestorePrenotazioni gestore;

    @BeforeEach void prepara() {
        archivio = new GestoreArchivio(new RepositoryMemoria());
        archivio.caricaArchivio();
        new GestoreAule(archivio).inserisciAula(new Aula("A1", "Aula", "Edificio A", 0, 30));
        new GestoreAule(archivio).inserisciAula(new Aula("A2", "Aula 2", "Edificio A", 0, 20));
        new GestoreDocenti(archivio).inserisciDocente(new Docente("doc@uni.it", "Ada", "Rossi"));
        new GestoreDocenti(archivio).inserisciDocente(new Docente("altro@uni.it", "Luca", "Bianchi"));
        gestore = new GestorePrenotazioni(archivio);
    }

    @Test void consenteIntervalliAdiacenti() {
        LocalDate data = LocalDate.of(2027, 1, 4);
        assertTrue(gestore.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Prima",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0)).isSuccesso());
        assertTrue(gestore.inserisciSingola("A1", "doc@uni.it", TipoAttivita.ESAME, "Seconda",
                data, LocalTime.of(10, 0), LocalTime.of(11, 0)).isSuccesso());
    }

    @Test void controllaConflittiPerAulaEPerDocente() {
        LocalDate data = LocalDate.of(2027, 1, 4);
        assertTrue(gestore.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Prima",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0)).isSuccesso());
        assertEquals(StatoEsito.CONFLITTO, gestore.inserisciSingola("A1", "altro@uni.it", TipoAttivita.LEZIONE, "Aula",
                data, LocalTime.of(9, 30), LocalTime.of(10, 30)).getStato());
        assertEquals(StatoEsito.CONFLITTO, gestore.inserisciSingola("A2", "doc@uni.it", TipoAttivita.LEZIONE, "Docente",
                data, LocalTime.of(9, 30), LocalTime.of(10, 30)).getStato());
    }

    @Test void serieSettimanaleIncludeUltimaDataUtileEOperazioneAtomica() {
        LocalDate inizio = LocalDate.of(2027, 1, 4);
        var esito = gestore.inserisciSerie("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Serie",
                inizio, inizio.plusDays(17), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertTrue(esito.isSuccesso());
        assertEquals(List.of(inizio, inizio.plusDays(7), inizio.plusDays(14)),
                esito.getValore().stream().map(Prenotazione::getData).toList());

        LocalDate altra = inizio.plusDays(28);
        assertTrue(gestore.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Conflitto",
                altra, LocalTime.of(9, 0), LocalTime.of(10, 0)).isSuccesso());
        int numeroPrima = gestore.getPrenotazioni().size();
        var fallita = gestore.inserisciSerie("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Serie 2",
                inizio.plusDays(21), inizio.plusDays(35), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertEquals(StatoEsito.CONFLITTO, fallita.getStato());
        assertEquals(numeroPrima, gestore.getPrenotazioni().size());
    }

    @Test void trovaAuleLibereEApplicaFiltriCombinati() {
        LocalDate data = LocalDate.of(2027, 1, 4);
        gestore.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Test",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertEquals(List.of("A2"), gestore.trovaAuleLibere(data, LocalTime.of(9, 0), LocalTime.of(10, 0))
                .stream().map(Aula::getCodice).toList());
        assertEquals(1, gestore.filtraPrenotazioni(new FiltroPrenotazioni("a1", "DOC@UNI.IT")).size());
        assertTrue(gestore.filtraPrenotazioni(new FiltroPrenotazioni("A2", "doc@uni.it")).isEmpty());
    }

    @Test void cancellaSingolaEOccorrenzeFuture() {
        LocalDate inizio = LocalDate.of(2027, 1, 4);
        var create = gestore.inserisciSerie("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Serie",
                inizio, inizio.plusDays(21), LocalTime.of(9, 0), LocalTime.of(10, 0));
        List<Prenotazione> occorrenze = create.getValore();
        assertTrue(gestore.cancellaSingola(occorrenze.get(1).getId()).isSuccesso());
        assertEquals(3, gestore.getPrenotazioni().size());
        assertTrue(gestore.cancellaOccorrenzeFuture(occorrenze.get(0).getSerieId(), occorrenze.get(2).getData()).isSuccesso());
        assertEquals(List.of(inizio), gestore.getPrenotazioni().stream().map(Prenotazione::getData).toList());
    }

    @Test void rifiutaOrariConSecondiEValoriNonValidi() {
        var esito = gestore.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Test",
                LocalDate.of(2027, 1, 4), LocalTime.of(9, 0, 1), LocalTime.of(10, 0));
        assertEquals(StatoEsito.VALIDAZIONE_FALLITA, esito.getStato());
    }
}
