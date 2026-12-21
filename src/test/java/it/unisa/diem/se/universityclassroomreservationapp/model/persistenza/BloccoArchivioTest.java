package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BloccoArchivioTest {
    @TempDir Path directory;

    @Test
    void impedisceDueIstanzeSulMedesimoArchivio() throws Exception {
        Path archivio = directory.resolve("archivio.json");
        try (BloccoArchivio primo = new BloccoArchivio(archivio)) {
            assertNotNull(primo);
            assertThrows(IOException.class, () -> new BloccoArchivio(archivio));
        }
        assertDoesNotThrow(() -> {
            try (BloccoArchivio secondo = new BloccoArchivio(archivio)) {
                assertNotNull(secondo);
                // Il blocco deve poter essere acquisito dopo il rilascio del primo.
            }
        });
    }
}
