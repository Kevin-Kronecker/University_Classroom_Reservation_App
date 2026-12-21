package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArchivioSnapshotTest {
    @Test void copiaLeListeELeEsponeComeNonModificabili() {
        List<Aula> aule = new ArrayList<>();
        aule.add(new Aula("A1", "Aula", "A", 0, 20));
        ArchivioSnapshot snapshot = new ArchivioSnapshot(aule, List.of(), List.of(), List.of());
        aule.clear();
        assertEquals(1, snapshot.getAule().size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.getAule().clear());
    }
}
