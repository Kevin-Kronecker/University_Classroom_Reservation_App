package it.unisa.diem.se.universityclassroomreservationapp;

import it.unisa.diem.se.universityclassroomreservationapp.model.aule.GestoreAule;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.IntGestoreAule;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.GestoreDocenti;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.IntGestoreDocenti;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.BloccoArchivio;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.GestoreArchivio;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.JsonArchivioRepository;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.GestorePrenotazioni;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.IntGestorePrenotazioni;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Crea i servizi applicativi condivisi dall'interfaccia. */
public class AppBootstrap implements AutoCloseable {
    private final BloccoArchivio bloccoArchivio;
    private final GestoreArchivio archivio;
    private final IntGestoreAule aule;
    private final IntGestoreDocenti docenti;
    private final IntGestorePrenotazioni prenotazioni;

    /** Inizializza i servizi e riserva l'archivio per questa istanza. */
    public AppBootstrap() throws IOException {
        Path percorso = Paths.get(System.getProperty("user.home"),
                ".university-classroom-reservation-app", "archivio.json");
        bloccoArchivio = new BloccoArchivio(percorso);
        archivio = new GestoreArchivio(new JsonArchivioRepository(percorso));
        archivio.caricaArchivio();
        aule = new GestoreAule(archivio);
        docenti = new GestoreDocenti(archivio);
        prenotazioni = new GestorePrenotazioni(archivio);
    }

    /** Restituisce il gestore dell’archivio condiviso. */
    public GestoreArchivio getArchivio() { return archivio; }
    /** Restituisce il servizio per la gestione delle aule. */
    public IntGestoreAule getAule() { return aule; }
    /** Restituisce il servizio per la gestione dei docenti. */
    public IntGestoreDocenti getDocenti() { return docenti; }
    /** Restituisce il servizio per la gestione delle prenotazioni. */
    public IntGestorePrenotazioni getPrenotazioni() { return prenotazioni; }

    /** Rilascia il blocco sul file quando l'applicazione viene chiusa. */
    @Override
    public void close() throws IOException {
        bloccoArchivio.close();
    }
}
