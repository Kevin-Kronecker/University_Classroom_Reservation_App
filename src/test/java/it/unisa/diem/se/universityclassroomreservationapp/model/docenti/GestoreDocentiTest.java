package it.unisa.diem.se.universityclassroomreservationapp.model.docenti;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.se.universityclassroomreservationapp.common.StatoEsito;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.GestoreAule;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.GestoreArchivio;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.GestorePrenotazioni;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.TipoAttivita;
import it.unisa.diem.se.universityclassroomreservationapp.support.RepositoryMemoria;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GestoreDocentiTest {
    private GestoreArchivio archivio;
    private GestoreDocenti gestore;
    private GestoreAule aule;
    private GestorePrenotazioni prenotazioni;

    @BeforeEach void prepara() {
        archivio = new GestoreArchivio(new RepositoryMemoria());
        archivio.caricaArchivio();
        gestore = new GestoreDocenti(archivio);
        aule = new GestoreAule(archivio);
        prenotazioni = new GestorePrenotazioni(archivio);
    }

    @Test void emailUnivocaCaseInsensitive() {
        assertTrue(gestore.inserisciDocente(new Docente("doc@uni.it", "Ada", "Rossi")).isSuccesso());
        assertEquals(StatoEsito.DUPLICATO, gestore.inserisciDocente(new Docente("DOC@UNI.IT", "Luca", "Bianchi")).getStato());
    }

    @Test void ordinaPerCognomeEQuindiPerNome() {
        gestore.inserisciDocente(new Docente("b@uni.it", "Luca", "Rossi"));
        gestore.inserisciDocente(new Docente("a@uni.it", "Ada", "Rossi"));
        gestore.inserisciDocente(new Docente("c@uni.it", "Piero", "Bianchi"));
        List<Docente> risultati = gestore.getDocentiOrdinati();
        assertEquals("Bianchi", risultati.get(0).getCognome());
        assertEquals("Ada", risultati.get(1).getNome());
    }

    @Test void modificaDocenteAggiornaIlRiferimentoNellePrenotazioni() {
        aule.inserisciAula(new Aula("A1", "Aula", "A", 0, 20));
        gestore.inserisciDocente(new Docente("doc@uni.it", "Ada", "Rossi"));
        prenotazioni.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Test",
                LocalDate.of(2027, 1, 4), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertTrue(gestore.modificaDocente("doc@uni.it", "Ada", "Bianchi").isSuccesso());
        assertEquals("Bianchi", archivio.leggiSnapshot().getPrenotazioni().get(0).getDocente().getCognome());
    }

    @Test void bloccaLaCancellazioneDelDocenteReferenziato() {
        aule.inserisciAula(new Aula("A1", "Aula", "A", 0, 20));
        gestore.inserisciDocente(new Docente("doc@uni.it", "Ada", "Rossi"));
        prenotazioni.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Test",
                LocalDate.of(2027, 1, 4), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertEquals(StatoEsito.CANCELLAZIONE_BLOCCATA, gestore.rimuoviDocente("doc@uni.it").getStato());
    }
}
