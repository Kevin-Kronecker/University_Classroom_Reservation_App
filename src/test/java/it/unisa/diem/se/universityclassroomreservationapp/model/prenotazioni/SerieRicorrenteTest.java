package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SerieRicorrenteTest {
    @Test void riduceLaDataFinaleSenzaModificareLaSerieOriginale() {
        SerieRicorrente serie = new SerieRicorrente(UUID.randomUUID(),
                LocalDate.of(2027, 1, 4), LocalDate.of(2027, 2, 1));
        SerieRicorrente ridotta = serie.conTermine(LocalDate.of(2027, 1, 18));
        assertEquals(LocalDate.of(2027, 2, 1), serie.getDataTermine());
        assertEquals(LocalDate.of(2027, 1, 18), ridotta.getDataTermine());
    }

    @Test void rifiutaUnTerminePrecedenteAllInizio() {
        assertThrows(IllegalArgumentException.class, () -> new SerieRicorrente(UUID.randomUUID(),
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 9)));
    }
}
