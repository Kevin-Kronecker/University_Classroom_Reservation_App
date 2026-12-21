package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.Prenotazione;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.SerieRicorrente;
import java.util.Collection;
import java.util.List;

/** Snapshot immutabile dello stato applicativo, usato da servizi e persistenza. */
public class ArchivioSnapshot {
    private final List<Aula> aule;
    private final List<Docente> docenti;
    private final List<Prenotazione> prenotazioni;
    private final List<SerieRicorrente> serie;

    /** Crea uno snapshot copiando le quattro collezioni ricevute. */
    public ArchivioSnapshot(Collection<Aula> aule, Collection<Docente> docenti,
            Collection<Prenotazione> prenotazioni, Collection<SerieRicorrente> serie) {
        this.aule = List.copyOf(aule);
        this.docenti = List.copyOf(docenti);
        this.prenotazioni = List.copyOf(prenotazioni);
        this.serie = List.copyOf(serie);
    }

    /** Restituisce uno snapshot senza dati. */
    public static ArchivioSnapshot vuoto() {
        return new ArchivioSnapshot(List.of(), List.of(), List.of(), List.of());
    }

    /** Restituisce le aule registrate. */
    public List<Aula> getAule() { return aule; }
    /** Restituisce i docenti registrati. */
    public List<Docente> getDocenti() { return docenti; }
    /** Restituisce le prenotazioni registrate. */
    public List<Prenotazione> getPrenotazioni() { return prenotazioni; }
    /** Restituisce le serie ricorrenti registrate. */
    public List<SerieRicorrente> getSerie() { return serie; }
}
