package it.unisa.diem.se.universityclassroomreservationapp.model.aule;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AulaTest {
    @Test void normalizzaIValoriTestuali() {
        Aula aula = new Aula(" A1 ", " Aula Magna ", " Edificio A ", 0, 120);
        assertEquals("A1", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio A", aula.getEdificio());
    }

    @Test void rifiutaCapienzaNonPositivaECampiVuoti() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula", "A", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Aula(" ", "Aula", "A", 0, 10));
    }
}
