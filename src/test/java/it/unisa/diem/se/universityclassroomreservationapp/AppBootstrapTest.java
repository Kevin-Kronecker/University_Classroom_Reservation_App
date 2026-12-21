package it.unisa.diem.se.universityclassroomreservationapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

/** Verifica la creazione e il rilascio dei servizi applicativi. */
@ResourceLock(Resources.SYSTEM_PROPERTIES)
class AppBootstrapTest {

    @TempDir
    Path homeTemporaneo;

    private String homePrecedente;

    @BeforeEach
    void impostaHomeTemporanea() {
        homePrecedente = System.getProperty("user.home");
        System.setProperty("user.home", homeTemporaneo.toString());
    }

    @AfterEach
    void ripristinaHome() {
        if (homePrecedente == null) {
            System.clearProperty("user.home");
        } else {
            System.setProperty("user.home", homePrecedente);
        }
    }

    @Test
    void inizializzaTuttiIServiziConArchivioVuoto() throws IOException {
        try (AppBootstrap bootstrap = new AppBootstrap()) {
            assertNotNull(bootstrap.getArchivio());
            assertNotNull(bootstrap.getAule());
            assertNotNull(bootstrap.getDocenti());
            assertNotNull(bootstrap.getPrenotazioni());

            assertTrue(bootstrap.getArchivio().leggiSnapshot().getAule().isEmpty());
            assertTrue(bootstrap.getArchivio().leggiSnapshot().getDocenti().isEmpty());
            assertTrue(bootstrap.getArchivio().leggiSnapshot().getPrenotazioni().isEmpty());
            assertTrue(bootstrap.getArchivio().leggiSnapshot().getSerie().isEmpty());

            Path fileBlocco = homeTemporaneo
                    .resolve(".university-classroom-reservation-app")
                    .resolve("archivio.json.lock");
            assertTrue(Files.exists(fileBlocco), "Il file di blocco deve essere creato all'avvio.");
        }
    }

    @Test
    void impedisceUnaSecondaIstanzaEConsenteUnNuovoAvvioDopoLaChiusura() throws IOException {
        try (AppBootstrap prima = new AppBootstrap()) {
            assertThrows(IOException.class, AppBootstrap::new,
                    "Una seconda istanza non deve poter utilizzare lo stesso archivio.");
        }

        try (AppBootstrap seconda = new AppBootstrap()) {
            assertNotNull(seconda.getArchivio(),
                    "Dopo la chiusura della prima istanza il blocco deve essere rilasciato.");
        }
    }

    @Test
    void collegaIServiziAllArchivioEPersistenzaLeModifiche() throws IOException {
        try (AppBootstrap bootstrap = new AppBootstrap()) {
            assertTrue(bootstrap.getAule().inserisciAula(
                    new Aula("AULA-01", "Aula Magna", "Edificio A", 0, 120)).isSuccesso());
            assertTrue(bootstrap.getDocenti().inserisciDocente(
                    new Docente("mario.rossi@unisa.it", "Mario", "Rossi")).isSuccesso());
        }

        try (AppBootstrap bootstrap = new AppBootstrap()) {
            assertEquals(1, bootstrap.getAule().getAule().size());
            assertEquals("AULA-01", bootstrap.getAule().getAule().get(0).getCodice());

            assertEquals(1, bootstrap.getDocenti().getDocentiOrdinati().size());
            assertEquals("mario.rossi@unisa.it",
                    bootstrap.getDocenti().getDocentiOrdinati().get(0).getEmail());

            Path archivio = homeTemporaneo
                    .resolve(".university-classroom-reservation-app")
                    .resolve("archivio.json");
            assertTrue(Files.exists(archivio), "L'archivio JSON deve essere creato al primo salvataggio.");
        }
    }
}
