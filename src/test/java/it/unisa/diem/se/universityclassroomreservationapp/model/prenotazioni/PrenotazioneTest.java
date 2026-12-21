package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PrenotazioneTest {
    @Test void intervalliAdiacentiNonSonoInConflitto() {
        Prenotazione prenotazione = crea(LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertFalse(prenotazione.siSovrappone(LocalTime.of(11, 0), LocalTime.of(12, 0)));
        assertFalse(prenotazione.siSovrappone(LocalTime.of(8, 0), LocalTime.of(9, 0)));
    }

    @Test void rilevaLeSovrapposizioniParzialiEInterne() {
        Prenotazione prenotazione = crea(LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertTrue(prenotazione.siSovrappone(LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertTrue(prenotazione.siSovrappone(LocalTime.of(9, 30), LocalTime.of(10, 0)));
    }

    @Test void rifiutaOrariConSecondi() {
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione(UUID.randomUUID(), null, new Aula("A1", "A", "E", 0, 20),
                        new Docente("a@b.it", "A", "B"), TipoAttivita.LEZIONE, "Test",
                        LocalDate.of(2027, 1, 1), LocalTime.of(9, 0, 1), LocalTime.of(10, 0)));
    }

    private Prenotazione crea(LocalTime inizio, LocalTime fine) {
        return new Prenotazione(UUID.randomUUID(), null, new Aula("A1", "Aula", "A", 0, 20),
                new Docente("a@b.it", "Ada", "Rossi"), TipoAttivita.LEZIONE, "Test",
                LocalDate.of(2027, 1, 1), inizio, fine);
    }
}
