package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.Prenotazione;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.SerieRicorrente;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.TipoAttivita;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonArchivioRepositoryTest {
    @TempDir Path directory;

    @Test void salvaECaricaLeEntitaConIReferimentiCorretti() throws Exception {
        Path file = directory.resolve("archivio.json");
        JsonArchivioRepository repository = new JsonArchivioRepository(file);
        Aula aula = new Aula("A1", "Aula", "Edificio A", 0, 30);
        Docente docente = new Docente("doc@uni.it", "Ada", "Rossi");
        LocalDate data = LocalDate.of(2027, 1, 4);
        Prenotazione prenotazione = new Prenotazione(UUID.randomUUID(), null, aula, docente,
                TipoAttivita.LEZIONE, "Analisi", data, LocalTime.of(9, 0), LocalTime.of(10, 0));
        ArchivioSnapshot originale = new ArchivioSnapshot(List.of(aula), List.of(docente), List.of(prenotazione), List.of());
        repository.salva(originale);
        ArchivioSnapshot letto = repository.carica();
        assertEquals(1, letto.getAule().size());
        assertEquals("A1", letto.getPrenotazioni().get(0).getAula().getCodice());
        assertSame(letto.getAule().get(0), letto.getPrenotazioni().get(0).getAula());
        assertSame(letto.getDocenti().get(0), letto.getPrenotazioni().get(0).getDocente());
    }

    @Test void conservaIlFileIncoerenteComeBackupPrimaDelPrimoSalvataggio() throws Exception {
        Path file = directory.resolve("archivio.json");
        byte[] contenutoOriginale = "{ non è JSON }".getBytes(StandardCharsets.UTF_8);
        Files.write(file, contenutoOriginale);
        JsonArchivioRepository repository = new JsonArchivioRepository(file);
        assertThrows(java.io.IOException.class, repository::carica);
        repository.salva(ArchivioSnapshot.vuoto());
        assertArrayEquals(contenutoOriginale, Files.readAllBytes(directory.resolve("archivio.json.bak")));
        assertEquals(0, repository.carica().getAule().size());
    }

    @Test void rifiutaUnaSerieSenzaOccorrenze() throws Exception {
        Path file = directory.resolve("serie.json");
        Files.writeString(file, "{\"schemaVersion\":1,\"aule\":[],\"docenti\":[],\"serieRicorrenti\":["
                + "{\"id\":\"" + UUID.randomUUID() + "\",\"dataInizio\":\"2027-01-04\",\"dataTermine\":\"2027-01-18\"}],"
                + "\"prenotazioni\":[]}", StandardCharsets.UTF_8);
        JsonArchivioRepository repository = new JsonArchivioRepository(file);
        assertThrows(java.io.IOException.class, repository::carica);
    }

    @Test void rifiutaOrariConSecondiNelFile() throws Exception {
        Path file = directory.resolve("orari.json");
        String json = "{\"schemaVersion\":1,\"aule\":[{\"codice\":\"A1\",\"nome\":\"Aula\",\"edificio\":\"A\",\"piano\":0,\"capienza\":20}],"
                + "\"docenti\":[{\"email\":\"a@b.it\",\"nome\":\"A\",\"cognome\":\"B\"}],"
                + "\"serieRicorrenti\":[],\"prenotazioni\":[{\"id\":\"" + UUID.randomUUID() + "\",\"serieId\":null,"
                + "\"codiceAula\":\"A1\",\"emailDocente\":\"a@b.it\",\"tipoAttivita\":\"LEZIONE\","
                + "\"denominazione\":\"Test\",\"data\":\"2027-01-04\",\"oraInizio\":\"09:00:30\",\"oraFine\":\"10:00\"}] }";
        Files.writeString(file, json, StandardCharsets.UTF_8);
        assertThrows(java.io.IOException.class, () -> new JsonArchivioRepository(file).carica());
    }
}
