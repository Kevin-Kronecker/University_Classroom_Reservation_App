package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.ArchivioSnapshot;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.GestoreArchivio;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.JsonArchivioRepository;
import it.unisa.diem.se.universityclassroomreservationapp.support.RepositoryMemoria;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;

/** Verifica funzionale su un archivio della dimensione indicata dal requisito prestazionale. */
class GestorePrenotazioniPrestazioniTest {
    @TempDir Path directory;

    @Test void ricercaEControlloSerieLavoranoConCinquantamilaPrenotazioni() throws Exception {
        List<Aula> aule = new ArrayList<>();
        List<Docente> docenti = new ArrayList<>();
        for (int i = 0; i < 200; i++) aule.add(new Aula(String.format("A%03d", i), "Aula " + i, "Edificio", 0, 30));
        for (int i = 0; i < 500; i++) docenti.add(new Docente("d" + i + "@uni.it", "Nome" + i, "Cognome" + i));

        List<Prenotazione> prenotazioni = new ArrayList<>(50000);
        LocalDate primoGiorno = LocalDate.of(2027, 1, 1);
        for (int giorno = 0; giorno < 364; giorno++) {
            LocalDate data = primoGiorno.plusDays(giorno);
            int auleDelGiorno = giorno < 132 ? 138 : 137;
            for (int indiceAula = 0; indiceAula < auleDelGiorno; indiceAula++) {
                Docente docente = docenti.get((giorno + indiceAula) % docenti.size());
                prenotazioni.add(new Prenotazione(UUID.randomUUID(), null, aule.get(indiceAula), docente,
                        TipoAttivita.LEZIONE, "Attività", data, LocalTime.of(9, 0), LocalTime.of(10, 0)));
            }
        }

        ArchivioSnapshot snapshot = new ArchivioSnapshot(aule, docenti, prenotazioni, List.of());
        GestoreArchivio archivio = new GestoreArchivio(new RepositoryMemoria(snapshot));
        archivio.caricaArchivio();
        GestorePrenotazioni gestore = new GestorePrenotazioni(archivio);

        assertTimeout(Duration.ofSeconds(1), () -> {
            assertEquals(62, gestore.trovaAuleLibere(primoGiorno, LocalTime.of(9, 15), LocalTime.of(9, 45)).size());
        });
        assertTimeout(Duration.ofSeconds(1), () -> {
            var esito = gestore.inserisciSerie("A000", "d0@uni.it", TipoAttivita.LEZIONE, "Prova",
                    primoGiorno, primoGiorno.plusDays(51 * 7), LocalTime.of(9, 15), LocalTime.of(9, 45));
            assertFalse(esito.isSuccesso());
            assertEquals(52, esito.getDateInConflitto().size());
        });
        assertTimeout(Duration.ofSeconds(1), () -> {
            assertEquals(364, gestore.filtraPrenotazioni(new FiltroPrenotazioni("A000", null)).size());
        });

        JsonArchivioRepository repository = new JsonArchivioRepository(directory.resolve("archivio-50000.json"));
        repository.salva(snapshot);
        assertTimeout(Duration.ofSeconds(5), () -> {
            assertEquals(50000, repository.carica().getPrenotazioni().size());
        });
    }
}
