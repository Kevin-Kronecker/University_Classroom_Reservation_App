package it.unisa.diem.se.universityclassroomreservationapp.common;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class OrariTest {
    @Test void accettaSoloOrariNelFormatoHHmm() {
        assertEquals(LocalTime.of(9, 5), Orari.parse("09:05"));
        assertThrows(IllegalArgumentException.class, () -> Orari.parse("9:05"));
        assertThrows(IllegalArgumentException.class, () -> Orari.parse("09:05:00"));
        assertThrows(IllegalArgumentException.class, () -> Orari.parse("24:00"));
        assertThrows(IllegalArgumentException.class, () -> Orari.parse("12:60"));
    }
}
