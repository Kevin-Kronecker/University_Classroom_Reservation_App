package it.unisa.diem.se.universityclassroomreservationapp.model.aule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class FiltroAuleTest {
    @Test
    void normalizzaIValoriVuoti() {
        FiltroAule filtro = new FiltroAule("  ", " A1 ", null);
        assertNull(filtro.getNome());
        assertEquals("A1", filtro.getCodice());
    }

    @Test
    void rifiutaUnaCapienzaMinimaNonPositiva() {
        assertThrows(IllegalArgumentException.class, () -> new FiltroAule(null, null, 0));
    }
}
