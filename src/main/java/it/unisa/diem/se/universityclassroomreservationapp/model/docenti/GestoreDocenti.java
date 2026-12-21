package it.unisa.diem.se.universityclassroomreservationapp.model.docenti;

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

/** Gestisce inserimento, modifica, ricerca e cancellazione dei docenti. */
public class GestoreDocenti implements IntGestoreDocenti {
    private final IntGestoreArchivio archivio;

    /** Crea il gestore utilizzando il servizio dell’archivio. */
    public GestoreDocenti(IntGestoreArchivio archivio) { this.archivio = archivio; }
    private static String chiave(String valore) { return valore.trim().toLowerCase(Locale.ROOT); }

    @Override
    public EsitoOperazione<Docente> inserisciDocente(Docente docente) {
        if (docente == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Docente", "inserire i dati del docente.");
        if (getDocenteConEmail(docente.getEmail()) != null) {
            return EsitoOperazione.erroreCampo(StatoEsito.DUPLICATO, "E-mail", "indirizzo già presente.");
        }
        try {
            archivio.eseguiTransazione(stato -> {
                List<Docente> docenti = new ArrayList<>(stato.getDocenti());
                docenti.add(docente);
                return new ArchivioSnapshot(stato.getAule(), docenti, stato.getPrenotazioni(), stato.getSerie());
            });
            return EsitoOperazione.ok(docente);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Salvataggio del docente non riuscito: " + ex.getMessage());
        }
    }

    @Override
    public EsitoOperazione<Docente> modificaDocente(String email, String nome, String cognome) {
        Docente precedente = getDocenteConEmail(email);
        if (precedente == null) return EsitoOperazione.errore(StatoEsito.NON_TROVATO, "Docente non trovato.");
        final Docente aggiornato;
        try {
            aggiornato = new Docente(precedente.getEmail(), nome, cognome);
        } catch (IllegalArgumentException ex) {
            String messaggio = ex.getMessage();
            int separatore = messaggio == null ? -1 : messaggio.indexOf(':');
            String campo = separatore < 0 ? "Dati" : messaggio.substring(0, separatore);
            String motivo = separatore < 0 ? "dati non validi." : messaggio.substring(separatore + 1).trim();
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, campo, motivo);
        }
        try {
            archivio.eseguiTransazione(stato -> {
                List<Docente> docenti = stato.getDocenti().stream()
                        .map(d -> chiave(d.getEmail()).equals(chiave(email)) ? aggiornato : d)
                        .collect(Collectors.toList());
                List<Prenotazione> prenotazioni = stato.getPrenotazioni().stream()
                        .map(p -> chiave(p.getDocente().getEmail()).equals(chiave(email))
                                ? p.conRiferimenti(p.getAula(), aggiornato) : p)
                        .collect(Collectors.toList());
                return new ArchivioSnapshot(stato.getAule(), docenti, prenotazioni, stato.getSerie());
            });
            return EsitoOperazione.ok(aggiornato);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Modifica del docente non salvata: " + ex.getMessage());
        }
    }

    @Override
    public EsitoOperazione<Void> rimuoviDocente(String email) {
        if (getDocenteConEmail(email) == null) return EsitoOperazione.errore(StatoEsito.NON_TROVATO, "Docente non trovato.");
        long numero = archivio.leggiSnapshot().getPrenotazioni().stream()
                .filter(p -> chiave(p.getDocente().getEmail()).equals(chiave(email))).count();
        if (numero > 0) return EsitoOperazione.bloccata((int) numero);
        try {
            archivio.eseguiTransazione(stato -> new ArchivioSnapshot(stato.getAule(),
                    stato.getDocenti().stream().filter(d -> !chiave(d.getEmail()).equals(chiave(email))).collect(Collectors.toList()),
                    stato.getPrenotazioni(), stato.getSerie()));
            return EsitoOperazione.ok(null);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Eliminazione del docente non salvata: " + ex.getMessage());
        }
    }

    @Override
    public Docente getDocenteConEmail(String email) {
        if (email == null || email.trim().isEmpty()) return null;
        return archivio.leggiSnapshot().getDocenti().stream()
                .filter(d -> chiave(d.getEmail()).equals(chiave(email))).findFirst().orElse(null);
    }

    @Override
    public List<Docente> getDocentiOrdinati() {
        return archivio.leggiSnapshot().getDocenti().stream()
                .sorted(Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    @Override
    public List<Docente> cercaDocenti(FiltroDocenti filtro) {
        if (filtro == null) return getDocentiOrdinati();
        return getDocentiOrdinati().stream()
                .filter(d -> filtro.getCognome() == null || d.getCognome().toLowerCase(Locale.ROOT).contains(filtro.getCognome().toLowerCase(Locale.ROOT)))
                .filter(d -> filtro.getEmail() == null || chiave(d.getEmail()).equals(chiave(filtro.getEmail())))
                .collect(Collectors.toList());
    }
}
