package it.unisa.diem.se.universityclassroomreservationapp.model.aule;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.se.universityclassroomreservationapp.common.StatoEsito;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.GestoreDocenti;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.GestoreArchivio;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.GestorePrenotazioni;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.TipoAttivita;
import it.unisa.diem.se.universityclassroomreservationapp.support.RepositoryMemoria;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GestoreAuleTest {
    private GestoreArchivio archivio;
    private GestoreAule gestore;
    private GestoreDocenti docenti;
    private GestorePrenotazioni prenotazioni;

    @BeforeEach void prepara() {
        archivio = new GestoreArchivio(new RepositoryMemoria());
        archivio.caricaArchivio();
        gestore = new GestoreAule(archivio);
        docenti = new GestoreDocenti(archivio);
        prenotazioni = new GestorePrenotazioni(archivio);
    }

    @Test void inserisceEBloccaCodiciDuplicatiSenzaDistinguereMaiuscole() {
        assertTrue(gestore.inserisciAula(new Aula("A1", "Aula", "A", 0, 20)).isSuccesso());
        assertEquals(StatoEsito.DUPLICATO, gestore.inserisciAula(new Aula("a1", "Seconda", "B", 1, 30)).getStato());
    }

    @Test void applicaFiltriCombinatiECapienzaMinimaInclusiva() {
        gestore.inserisciAula(new Aula("A1", "Aula Magna", "A", 0, 100));
        gestore.inserisciAula(new Aula("A2", "Aula Piccola", "A", 1, 20));
        assertEquals(1, gestore.cercaAule(new FiltroAule("MAGNA", "a1", 100)).size());
        assertEquals(0, gestore.cercaAule(new FiltroAule("MAGNA", "A2", 10)).size());
    }

    @Test void modificaAulaAggiornaAncheIlRiferimentoNellePrenotazioni() {
        gestore.inserisciAula(new Aula("A1", "Aula", "A", 0, 20));
        docenti.inserisciDocente(new Docente("doc@uni.it", "Ada", "Rossi"));
        prenotazioni.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Test",
                LocalDate.of(2027, 1, 4), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertTrue(gestore.modificaAula("A1", "Aula aggiornata", "B", 1, 40).isSuccesso());
        assertEquals("Aula aggiornata", archivio.leggiSnapshot().getPrenotazioni().get(0).getAula().getNome());
    }

    @Test void nonEliminaAuleCollegateAllePrenotazioni() {
        gestore.inserisciAula(new Aula("A1", "Aula", "A", 0, 20));
        docenti.inserisciDocente(new Docente("doc@uni.it", "Ada", "Rossi"));
        prenotazioni.inserisciSingola("A1", "doc@uni.it", TipoAttivita.LEZIONE, "Test",
                LocalDate.of(2027, 1, 4), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertEquals(StatoEsito.CANCELLAZIONE_BLOCCATA, gestore.rimuoviAula("A1").getStato());
    }
}
