package it.unisa.diem.se.universityclassroomreservationapp.model.aule;

import it.unisa.diem.se.universityclassroomreservationapp.common.EsitoOperazione;
import it.unisa.diem.se.universityclassroomreservationapp.common.StatoEsito;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.ArchivioSnapshot;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.IntGestoreArchivio;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.Prenotazione;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Gestisce inserimento, modifica, ricerca e cancellazione delle aule. */
public class GestoreAule implements IntGestoreAule {
    private final IntGestoreArchivio archivio;

    /** Crea il gestore utilizzando il servizio dell’archivio. */
    public GestoreAule(IntGestoreArchivio archivio) { this.archivio = archivio; }

    private static String chiave(String valore) { return valore.trim().toLowerCase(Locale.ROOT); }

    @Override
    public EsitoOperazione<Aula> inserisciAula(Aula aula) {
        if (aula == null) {
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Aula", "selezionare o inserire i dati dell'aula.");
        }
        if (getAulaConCodice(aula.getCodice()) != null) {
            return EsitoOperazione.erroreCampo(StatoEsito.DUPLICATO, "Codice", "codice aula già presente.");
        }
        try {
            archivio.eseguiTransazione(stato -> {
                List<Aula> aule = new ArrayList<>(stato.getAule());
                aule.add(aula);
                return new ArchivioSnapshot(aule, stato.getDocenti(), stato.getPrenotazioni(), stato.getSerie());
            });
            return EsitoOperazione.ok(aula);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Salvataggio dell'aula non riuscito: " + ex.getMessage());
        }
    }

    @Override
    public EsitoOperazione<Aula> modificaAula(String codice, String nome, String edificio, int piano, int capienza) {
        Aula precedente = getAulaConCodice(codice);
        if (precedente == null) {
            return EsitoOperazione.errore(StatoEsito.NON_TROVATO, "Aula non trovata.");
        }
        final Aula aggiornata;
        try {
            aggiornata = new Aula(precedente.getCodice(), nome, edificio, piano, capienza);
        } catch (IllegalArgumentException ex) {
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA,
                    campoDaMessaggio(ex.getMessage()), motivoDaMessaggio(ex.getMessage()));
        }

        try {
            archivio.eseguiTransazione(stato -> {
                List<Aula> aule = stato.getAule().stream()
                        .map(a -> chiave(a.getCodice()).equals(chiave(codice)) ? aggiornata : a)
                        .collect(Collectors.toList());
                List<Prenotazione> prenotazioni = stato.getPrenotazioni().stream()
                        .map(p -> chiave(p.getAula().getCodice()).equals(chiave(codice))
                                ? p.conRiferimenti(aggiornata, p.getDocente()) : p)
                        .collect(Collectors.toList());
                return new ArchivioSnapshot(aule, stato.getDocenti(), prenotazioni, stato.getSerie());
            });
            return EsitoOperazione.ok(aggiornata);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Modifica dell'aula non salvata: " + ex.getMessage());
        }
    }

    @Override
    public EsitoOperazione<Void> rimuoviAula(String codice) {
        Aula aula = getAulaConCodice(codice);
        if (aula == null) return EsitoOperazione.errore(StatoEsito.NON_TROVATO, "Aula non trovata.");
        long numero = archivio.leggiSnapshot().getPrenotazioni().stream()
                .filter(p -> chiave(p.getAula().getCodice()).equals(chiave(codice))).count();
        if (numero > 0) return EsitoOperazione.bloccata((int) numero);
        try {
            archivio.eseguiTransazione(stato -> new ArchivioSnapshot(
                    stato.getAule().stream().filter(a -> !chiave(a.getCodice()).equals(chiave(codice))).collect(Collectors.toList()),
                    stato.getDocenti(), stato.getPrenotazioni(), stato.getSerie()));
            return EsitoOperazione.ok(null);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Eliminazione dell'aula non salvata: " + ex.getMessage());
        }
    }

    @Override
    public List<Aula> getAule() {
        return List.copyOf(archivio.leggiSnapshot().getAule());
    }

    @Override
    public Aula getAulaConCodice(String codice) {
        if (codice == null || codice.trim().isEmpty()) return null;
        return getAule().stream().filter(a -> chiave(a.getCodice()).equals(chiave(codice))).findFirst().orElse(null);
    }

    @Override
    public List<Aula> cercaAule(FiltroAule filtro) {
        if (filtro == null) return getAule();
        return getAule().stream()
                .filter(a -> filtro.getNome() == null || a.getNome().toLowerCase(Locale.ROOT).contains(filtro.getNome().toLowerCase(Locale.ROOT)))
                .filter(a -> filtro.getCodice() == null || chiave(a.getCodice()).equals(chiave(filtro.getCodice())))
                .filter(a -> filtro.getCapienzaMinima() == null || a.getCapienza() >= filtro.getCapienzaMinima())
                .sorted(Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    private static String campoDaMessaggio(String messaggio) {
        if (messaggio == null || !messaggio.contains(":")) return "Dati";
        return messaggio.substring(0, messaggio.indexOf(':'));
    }
    private static String motivoDaMessaggio(String messaggio) {
        if (messaggio == null || !messaggio.contains(":")) return "dati non validi.";
        return messaggio.substring(messaggio.indexOf(':') + 1).trim();
    }
}
