package it.unisa.diem.se.universityclassroomreservationapp.support;

import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.ArchivioRepository;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.ArchivioSnapshot;
import java.io.IOException;

/** Repository in memoria usato dagli unit test, senza accesso al file system. */
public class RepositoryMemoria implements ArchivioRepository {
    private ArchivioSnapshot salvato = ArchivioSnapshot.vuoto();
    private boolean erroreSalvataggio;

    public RepositoryMemoria() { }

    public RepositoryMemoria(ArchivioSnapshot iniziale) { salvato = iniziale; }

    @Override public ArchivioSnapshot carica() { return salvato; }
    @Override public boolean esiste() { return true; }

    @Override
    public void salva(ArchivioSnapshot snapshot) throws IOException {
        if (erroreSalvataggio) throw new IOException("Errore di salvataggio simulato.");
        salvato = snapshot;
    }

    public void impostaErroreSalvataggio(boolean valore) { erroreSalvataggio = valore; }
    public ArchivioSnapshot getSalvato() { return salvato; }
}
