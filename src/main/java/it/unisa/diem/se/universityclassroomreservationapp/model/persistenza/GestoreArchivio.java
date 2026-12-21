package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import java.io.IOException;
import java.util.Objects;
import java.util.function.UnaryOperator;

/** Coordina lo stato in memoria e il salvataggio prima di confermare una modifica. */
public class GestoreArchivio implements IntGestoreArchivio {
    private final ArchivioRepository repository;
    private ArchivioSnapshot corrente;
    private String avvisoCaricamento;

    /** Crea il gestore associandolo al repository da utilizzare. */
    public GestoreArchivio(ArchivioRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repository obbligatorio");
    }

    /** Carica l'archivio e conserva un messaggio se il contenuto non è leggibile. */
    @Override
    public synchronized void caricaArchivio() {
        try {
            corrente = repository.carica();
            avvisoCaricamento = null;
        } catch (IOException ex) {
            corrente = ArchivioSnapshot.vuoto();
            avvisoCaricamento = ex.getMessage();
        }
    }

    /** Restituisce lo stato corrente, caricandolo se necessario. */
    @Override
    public synchronized ArchivioSnapshot leggiSnapshot() {
        if (corrente == null) caricaArchivio();
        return corrente;
    }

    /** Salva prima il nuovo stato e lo pubblica in memoria soltanto se il salvataggio riesce. */
    @Override
    public synchronized void eseguiTransazione(UnaryOperator<ArchivioSnapshot> modifica) throws IOException {
        Objects.requireNonNull(modifica, "Modifica obbligatoria");
        ArchivioSnapshot candidato = Objects.requireNonNull(modifica.apply(leggiSnapshot()),
                "La modifica deve restituire uno snapshot");
        repository.salva(candidato);
        corrente = candidato;
    }

    /** Restituisce l'eventuale avviso generato durante il caricamento iniziale. */
    /** Restituisce l’avviso relativo a un eventuale archivio non leggibile. */
    public synchronized String getAvvisoCaricamento() { return avvisoCaricamento; }
}
