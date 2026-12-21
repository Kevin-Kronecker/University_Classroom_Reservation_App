package it.unisa.diem.se.universityclassroomreservationapp.model.docenti;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class DocenteTest {
    @Test void normalizzaIValoriTestuali() {
        Docente docente = new Docente(" docente@uni.it ", " Ada ", " Rossi ");
        assertEquals("docente@uni.it", docente.getEmail());
        assertEquals("Ada", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    @Test void rifiutaEmailOCampiObbligatoriNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> new Docente("email-non-valida", "Ada", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("a@b.it", " ", "Rossi"));
    }
}
