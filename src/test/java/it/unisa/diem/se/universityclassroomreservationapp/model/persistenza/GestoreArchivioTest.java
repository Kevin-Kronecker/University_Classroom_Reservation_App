package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.support.RepositoryMemoria;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

class GestoreArchivioTest {
    @Test void mantieneLoStatoPrecedenteSeIlSalvataggioFallisce() throws Exception {
        RepositoryMemoria repository = new RepositoryMemoria();
        GestoreArchivio gestore = new GestoreArchivio(repository);
        gestore.caricaArchivio();
        gestore.eseguiTransazione(stato -> new ArchivioSnapshot(
                List.of(new Aula("A1", "Aula", "A", 0, 20)), stato.getDocenti(), stato.getPrenotazioni(), stato.getSerie()));
        ArchivioSnapshot valido = gestore.leggiSnapshot();
        repository.impostaErroreSalvataggio(true);
        assertThrows(IOException.class, () -> gestore.eseguiTransazione(stato -> ArchivioSnapshot.vuoto()));
        assertSame(valido, gestore.leggiSnapshot());
        assertSame(valido, repository.getSalvato());
    }

    @Test void caricaArchivioVuotoQuandoNonEsisteAncoraUnArchivio() {
        GestoreArchivio gestore = new GestoreArchivio(new RepositoryMemoria());
        gestore.caricaArchivio();
        assertTrue(gestore.leggiSnapshot().getAule().isEmpty());
        assertNull(gestore.getAvvisoCaricamento());
    }
}
