package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class FiltroPrenotazioniTest {
    @Test
    void normalizzaIFiltriFacoltativi() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(" A1 ", " ");
        assertEquals("A1", filtro.getCodiceAula());
        assertNull(filtro.getEmailDocente());
    }
}
