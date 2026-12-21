package it.unisa.diem.se.universityclassroomreservationapp.model.docenti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class FiltroDocentiTest {
    @Test
    void normalizzaSpaziEValoriVuoti() {
        FiltroDocenti filtro = new FiltroDocenti(" Rossi ", " ");
        assertEquals("Rossi", filtro.getCognome());
        assertNull(filtro.getEmail());
    }
}
