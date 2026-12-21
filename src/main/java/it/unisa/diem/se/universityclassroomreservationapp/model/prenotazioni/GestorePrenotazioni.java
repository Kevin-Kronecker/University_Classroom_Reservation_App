package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

import it.unisa.diem.se.universityclassroomreservationapp.common.EsitoOperazione;
import it.unisa.diem.se.universityclassroomreservationapp.common.Orari;
import it.unisa.diem.se.universityclassroomreservationapp.common.StatoEsito;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.ArchivioSnapshot;
import it.unisa.diem.se.universityclassroomreservationapp.model.persistenza.IntGestoreArchivio;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Gestisce disponibilità, inserimento, consultazione e cancellazione delle prenotazioni. */
public class GestorePrenotazioni implements IntGestorePrenotazioni {
    private final IntGestoreArchivio archivio;

    /* Indici semplici per data e risorsa. Sono ricostruiti quando cambia lo snapshot. */
    private ArchivioSnapshot snapshotIndicizzato;
    private final Map<LocalDate, Map<String, List<Prenotazione>>> perAula = new HashMap<>();
    private final Map<LocalDate, Map<String, List<Prenotazione>>> perDocente = new HashMap<>();

    /** Crea il gestore utilizzando il servizio dell’archivio. */
    public GestorePrenotazioni(IntGestoreArchivio archivio) { this.archivio = archivio; }

    private static String chiave(String valore) { return valore.trim().toLowerCase(Locale.ROOT); }

    private synchronized ArchivioSnapshot preparaIndici() {
        ArchivioSnapshot snapshot = archivio.leggiSnapshot();
        if (snapshot == snapshotIndicizzato) return snapshot;

        perAula.clear();
        perDocente.clear();
        for (Prenotazione prenotazione : snapshot.getPrenotazioni()) {
            aggiungi(perAula, prenotazione.getData(), chiave(prenotazione.getAula().getCodice()), prenotazione);
            aggiungi(perDocente, prenotazione.getData(), chiave(prenotazione.getDocente().getEmail()), prenotazione);
        }
        snapshotIndicizzato = snapshot;
        return snapshot;
    }

    private static void aggiungi(Map<LocalDate, Map<String, List<Prenotazione>>> indice,
                                 LocalDate data, String risorsa, Prenotazione prenotazione) {
        indice.computeIfAbsent(data, chiaveData -> new HashMap<>())
                .computeIfAbsent(risorsa, chiaveRisorsa -> new ArrayList<>())
                .add(prenotazione);
    }

    private static boolean haConflitto(Map<LocalDate, Map<String, List<Prenotazione>>> indice,
                                       LocalDate data, String risorsa, LocalTime inizio, LocalTime fine) {
        Map<String, List<Prenotazione>> delGiorno = indice.get(data);
        if (delGiorno == null) return false;
        List<Prenotazione> candidate = delGiorno.get(risorsa);
        if (candidate == null) return false;
        for (Prenotazione prenotazione : candidate) {
            if (prenotazione.siSovrappone(inizio, fine)) return true;
        }
        return false;
    }

    private List<LocalDate> conflitti(String codiceAula, String emailDocente,
                                     List<LocalDate> date, LocalTime inizio, LocalTime fine) {
        preparaIndici();
        Set<LocalDate> dateInConflitto = new LinkedHashSet<>();
        String aula = chiave(codiceAula);
        String docente = chiave(emailDocente);
        for (LocalDate data : date) {
            if (haConflitto(perAula, data, aula, inizio, fine)
                    || haConflitto(perDocente, data, docente, inizio, fine)) {
                dateInConflitto.add(data);
            }
        }
        List<LocalDate> risultato = new ArrayList<>(dateInConflitto);
        Collections.sort(risultato);
        return risultato;
    }

    private static <T> EsitoOperazione<T> erroreTempo(LocalTime inizio, LocalTime fine) {
        if (!Orari.valido(inizio)) {
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA,
                    "Ora inizio", "utilizzare il formato HH:mm con precisione al minuto.");
        }
        if (!Orari.valido(fine)) {
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA,
                    "Ora fine", "utilizzare il formato HH:mm con precisione al minuto.");
        }
        if (!inizio.isBefore(fine)) {
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA,
                    "Ora fine", "deve essere successiva all'ora di inizio.");
        }
        return null;
    }

    @Override
    public List<Aula> trovaAuleLibere(LocalDate data, LocalTime inizio, LocalTime fine) {
        if (data == null || !Orari.valido(inizio) || !Orari.valido(fine) || !inizio.isBefore(fine)) {
            return List.of();
        }
        ArchivioSnapshot snapshot = preparaIndici();
        return snapshot.getAule().stream()
                .filter(aula -> !haConflitto(perAula, data, chiave(aula.getCodice()), inizio, fine))
                .sorted(Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    @Override
    public EsitoOperazione<Prenotazione> inserisciSingola(String codiceAula, String emailDocente,
            TipoAttivita tipo, String denominazione, LocalDate data, LocalTime inizio, LocalTime fine) {
        if (codiceAula == null || codiceAula.trim().isEmpty()) {
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Codice aula", "campo obbligatorio.");
        }
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "E-mail docente", "campo obbligatorio.");
        }
        if (data == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Data", "campo obbligatorio.");
        EsitoOperazione<Prenotazione> erroreOrario = erroreTempo(inizio, fine);
        if (erroreOrario != null) return erroreOrario;
        if (tipo == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Tipo attività", "selezionare un valore.");
        if (denominazione == null || denominazione.trim().isEmpty()) {
            return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Denominazione", "campo obbligatorio.");
        }

        ArchivioSnapshot snapshot = archivio.leggiSnapshot();
        Aula aula = snapshot.getAule().stream().filter(a -> chiave(a.getCodice()).equals(chiave(codiceAula))).findFirst().orElse(null);
        if (aula == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Codice aula", "aula non presente nell'archivio.");
        Docente docente = snapshot.getDocenti().stream().filter(d -> chiave(d.getEmail()).equals(chiave(emailDocente))).findFirst().orElse(null);
        if (docente == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "E-mail docente", "docente non presente nell'archivio.");

        List<LocalDate> date = List.of(data);
        List<LocalDate> conflitti = conflitti(aula.getCodice(), docente.getEmail(), date, inizio, fine);
        if (!conflitti.isEmpty()) return EsitoOperazione.conflitti(conflitti);

        Prenotazione prenotazione = new Prenotazione(UUID.randomUUID(), null, aula, docente,
                tipo, denominazione, data, inizio, fine);
        try {
            archivio.eseguiTransazione(stato -> {
                List<Prenotazione> prenotazioni = new ArrayList<>(stato.getPrenotazioni());
                prenotazioni.add(prenotazione);
                return new ArchivioSnapshot(stato.getAule(), stato.getDocenti(), prenotazioni, stato.getSerie());
            });
            return EsitoOperazione.ok(prenotazione);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Prenotazione non salvata: " + ex.getMessage());
        }
    }

    @Override
    public EsitoOperazione<List<Prenotazione>> inserisciSerie(String codiceAula, String emailDocente,
            TipoAttivita tipo, String denominazione, LocalDate inizio, LocalDate termine,
            LocalTime oraInizio, LocalTime oraFine) {
        if (inizio == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Data inizio", "campo obbligatorio.");
        if (termine == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Data termine", "campo obbligatorio.");
        if (termine.isBefore(inizio)) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Data termine", "non può precedere la data iniziale.");
        if (codiceAula == null || codiceAula.trim().isEmpty()) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Codice aula", "campo obbligatorio.");
        if (emailDocente == null || emailDocente.trim().isEmpty()) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "E-mail docente", "campo obbligatorio.");
        EsitoOperazione<List<Prenotazione>> erroreOrario = erroreTempo(oraInizio, oraFine);
        if (erroreOrario != null) return erroreOrario;
        if (tipo == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Tipo attività", "selezionare un valore.");
        if (denominazione == null || denominazione.trim().isEmpty()) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Denominazione", "campo obbligatorio.");

        ArchivioSnapshot snapshot = archivio.leggiSnapshot();
        Aula aula = snapshot.getAule().stream().filter(a -> chiave(a.getCodice()).equals(chiave(codiceAula))).findFirst().orElse(null);
        if (aula == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "Codice aula", "aula non presente nell'archivio.");
        Docente docente = snapshot.getDocenti().stream().filter(d -> chiave(d.getEmail()).equals(chiave(emailDocente))).findFirst().orElse(null);
        if (docente == null) return EsitoOperazione.erroreCampo(StatoEsito.VALIDAZIONE_FALLITA, "E-mail docente", "docente non presente nell'archivio.");

        List<LocalDate> date = new ArrayList<>();
        for (LocalDate data = inizio; !data.isAfter(termine); data = data.plusDays(7)) date.add(data);
        List<LocalDate> dateInConflitto = conflitti(aula.getCodice(), docente.getEmail(), date, oraInizio, oraFine);
        if (!dateInConflitto.isEmpty()) return EsitoOperazione.conflitti(dateInConflitto);

        UUID serieId = UUID.randomUUID();
        SerieRicorrente serie = new SerieRicorrente(serieId, inizio, termine);
        List<Prenotazione> nuovePrenotazioni = date.stream()
                .map(data -> new Prenotazione(UUID.randomUUID(), serieId, aula, docente,
                        tipo, denominazione, data, oraInizio, oraFine))
                .collect(Collectors.toList());
        try {
            archivio.eseguiTransazione(stato -> {
                List<Prenotazione> prenotazioni = new ArrayList<>(stato.getPrenotazioni());
                prenotazioni.addAll(nuovePrenotazioni);
                List<SerieRicorrente> serieEsistenti = new ArrayList<>(stato.getSerie());
                serieEsistenti.add(serie);
                return new ArchivioSnapshot(stato.getAule(), stato.getDocenti(), prenotazioni, serieEsistenti);
            });
            return EsitoOperazione.ok(List.copyOf(nuovePrenotazioni));
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Serie non salvata: " + ex.getMessage());
        }
    }

    @Override
    public List<Prenotazione> getPrenotazioni() {
        return archivio.leggiSnapshot().getPrenotazioni().stream()
                .sorted(Comparator.comparing(Prenotazione::getData)
                        .thenComparing(Prenotazione::getOraInizio)
                        .thenComparing(p -> p.getAula().getCodice(), String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    @Override
    public List<Prenotazione> filtraPrenotazioni(FiltroPrenotazioni filtro) {
        if (filtro == null) return getPrenotazioni();
        return getPrenotazioni().stream()
                .filter(p -> filtro.getCodiceAula() == null || chiave(p.getAula().getCodice()).equals(chiave(filtro.getCodiceAula())))
                .filter(p -> filtro.getEmailDocente() == null || chiave(p.getDocente().getEmail()).equals(chiave(filtro.getEmailDocente())))
                .collect(Collectors.toList());
    }

    @Override
    public EsitoOperazione<Void> cancellaSingola(UUID id) {
        if (id == null) return EsitoOperazione.errore(StatoEsito.NON_TROVATO, "Prenotazione non selezionata.");
        ArchivioSnapshot snapshot = archivio.leggiSnapshot();
        Prenotazione target = snapshot.getPrenotazioni().stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
        if (target == null) return EsitoOperazione.errore(StatoEsito.NON_TROVATO, "Prenotazione non trovata.");
        try {
            archivio.eseguiTransazione(stato -> {
                List<Prenotazione> prenotazioni = stato.getPrenotazioni().stream()
                        .filter(p -> !p.getId().equals(id)).collect(Collectors.toList());
                List<SerieRicorrente> serie = new ArrayList<>(stato.getSerie());
                if (target.getSerieId() != null && prenotazioni.stream().noneMatch(p -> target.getSerieId().equals(p.getSerieId()))) {
                    serie.removeIf(s -> s.getId().equals(target.getSerieId()));
                }
                return new ArchivioSnapshot(stato.getAule(), stato.getDocenti(), prenotazioni, serie);
            });
            return EsitoOperazione.ok(null);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Cancellazione non salvata: " + ex.getMessage());
        }
    }

    @Override
    public EsitoOperazione<Void> cancellaOccorrenzeFuture(UUID serieId, LocalDate daData) {
        if (serieId == null || daData == null) return EsitoOperazione.errore(StatoEsito.NON_TROVATO, "Selezionare un'occorrenza della serie.");
        ArchivioSnapshot snapshot = archivio.leggiSnapshot();
        boolean esisteOccorrenza = snapshot.getPrenotazioni().stream()
                .anyMatch(p -> serieId.equals(p.getSerieId()) && daData.equals(p.getData()));
        if (!esisteOccorrenza) return EsitoOperazione.errore(StatoEsito.NON_TROVATO, "Serie o occorrenza non trovata.");
        try {
            archivio.eseguiTransazione(stato -> {
                List<Prenotazione> prenotazioni = stato.getPrenotazioni().stream()
                        .filter(p -> !serieId.equals(p.getSerieId()) || p.getData().isBefore(daData))
                        .collect(Collectors.toList());
                List<Prenotazione> rimaste = prenotazioni.stream()
                        .filter(p -> serieId.equals(p.getSerieId())).collect(Collectors.toList());
                List<SerieRicorrente> serie = new ArrayList<>();
                for (SerieRicorrente elemento : stato.getSerie()) {
                    if (!elemento.getId().equals(serieId)) {
                        serie.add(elemento);
                    } else if (!rimaste.isEmpty()) {
                        LocalDate ultima = rimaste.stream().map(Prenotazione::getData)
                                .max(LocalDate::compareTo).orElse(elemento.getDataInizio());
                        serie.add(elemento.conTermine(ultima));
                    }
                }
                return new ArchivioSnapshot(stato.getAule(), stato.getDocenti(), prenotazioni, serie);
            });
            return EsitoOperazione.ok(null);
        } catch (IOException ex) {
            return EsitoOperazione.errore(StatoEsito.ERRORE_PERSISTENZA, "Cancellazione della serie non salvata: " + ex.getMessage());
        }
    }
}
