package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import it.unisa.diem.se.universityclassroomreservationapp.common.Orari;
import it.unisa.diem.se.universityclassroomreservationapp.model.aule.Aula;
import it.unisa.diem.se.universityclassroomreservationapp.model.docenti.Docente;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.Prenotazione;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.SerieRicorrente;
import it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni.TipoAttivita;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Lettura e scrittura dell'archivio JSON UTF-8 con backup e sostituzione atomica. */
public class JsonArchivioRepository implements ArchivioRepository {
    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private boolean backupPendiente;

    /** Crea il repository che utilizza il percorso JSON indicato. */
    public JsonArchivioRepository(Path file) {
        if (file == null) throw new IllegalArgumentException("Percorso archivio obbligatorio.");
        this.file = file.toAbsolutePath().normalize();
    }

    /** Indica se il file JSON esiste. */
    @Override
    public boolean esiste() { return Files.exists(file); }

    /** Legge e valida il file JSON, ricostruendo i riferimenti tra le entità. */
    @Override
    public ArchivioSnapshot carica() throws IOException {
        if (!esiste()) return ArchivioSnapshot.vuoto();
        try {
            JsonNode root = mapper.readTree(Files.readString(file, StandardCharsets.UTF_8));
            if (root == null || !root.isObject()) throw new IOException("Il contenuto JSON non è un oggetto.");
            JsonNode versione = root.get("schemaVersion");
            if (versione == null || !versione.isIntegralNumber() || versione.asInt() != 1) {
                throw new IOException("Versione archivio non supportata.");
            }
            verificaArray(root, "aule");
            verificaArray(root, "docenti");
            verificaArray(root, "serieRicorrenti");
            verificaArray(root, "prenotazioni");

            Map<String, Aula> aule = new LinkedHashMap<>();
            Map<String, Docente> docenti = new LinkedHashMap<>();
            for (JsonNode nodo : root.get("aule")) {
                int piano = intero(nodo, "piano");
                int capienza = intero(nodo, "capienza");
                Aula aula = new Aula(obbligatorio(nodo, "codice"), obbligatorio(nodo, "nome"),
                        obbligatorio(nodo, "edificio"), piano, capienza);
                if (aule.put(chiave(aula.getCodice()), aula) != null) throw new IOException("Codice aula duplicato.");
            }

            for (JsonNode nodo : root.get("docenti")) {
                Docente docente = new Docente(obbligatorio(nodo, "email"),
                        obbligatorio(nodo, "nome"), obbligatorio(nodo, "cognome"));
                if (docenti.put(chiave(docente.getEmail()), docente) != null) throw new IOException("E-mail docente duplicata.");
            }

            List<SerieRicorrente> serie = new ArrayList<>();
            Map<UUID, SerieRicorrente> seriePerId = new HashMap<>();
            for (JsonNode nodo : root.get("serieRicorrenti")) {
                SerieRicorrente elemento = new SerieRicorrente(
                        UUID.fromString(obbligatorio(nodo, "id")),
                        LocalDate.parse(obbligatorio(nodo, "dataInizio")),
                        LocalDate.parse(obbligatorio(nodo, "dataTermine")));
                if (seriePerId.put(elemento.getId(), elemento) != null) throw new IOException("Identificativo serie duplicato.");
                serie.add(elemento);
            }

            List<Prenotazione> prenotazioni = new ArrayList<>();
            Set<UUID> identificativi = new HashSet<>();
            for (JsonNode nodo : root.get("prenotazioni")) {
                String codiceAula = obbligatorio(nodo, "codiceAula");
                String emailDocente = obbligatorio(nodo, "emailDocente");
                Aula aula = aule.get(chiave(codiceAula));
                Docente docente = docenti.get(chiave(emailDocente));
                if (aula == null || docente == null) throw new IOException("Riferimento ad aula o docente inesistente.");

                JsonNode nodoSerie = nodo.get("serieId");
                UUID serieId = nodoSerie == null || nodoSerie.isNull() ? null : UUID.fromString(nodoSerie.asText());
                if (serieId != null && !seriePerId.containsKey(serieId)) throw new IOException("Serie associata non trovata.");

                Prenotazione prenotazione = new Prenotazione(
                        UUID.fromString(obbligatorio(nodo, "id")), serieId, aula, docente,
                        TipoAttivita.valueOf(obbligatorio(nodo, "tipoAttivita")),
                        obbligatorio(nodo, "denominazione"),
                        LocalDate.parse(obbligatorio(nodo, "data")),
                        Orari.parse(obbligatorio(nodo, "oraInizio")),
                        Orari.parse(obbligatorio(nodo, "oraFine")));
                if (!identificativi.add(prenotazione.getId())) throw new IOException("Identificativo prenotazione duplicato.");
                prenotazioni.add(prenotazione);
            }

            validaSerie(serie, prenotazioni);
            validaConflitti(prenotazioni);
            return new ArchivioSnapshot(aule.values(), docenti.values(), prenotazioni, serie);
        } catch (Exception ex) {
            backupPendiente = true;
            if (ex instanceof IOException) throw new IOException("Archivio illeggibile o incoerente: " + ex.getMessage(), ex);
            throw new IOException("Archivio illeggibile o incoerente: " + ex.getMessage(), ex);
        }
    }

    private static void verificaArray(JsonNode root, String nome) throws IOException {
        if (!root.has(nome) || !root.get(nome).isArray()) {
            throw new IOException("Il campo '" + nome + "' deve essere un array.");
        }
    }

    private static String obbligatorio(JsonNode nodo, String campo) throws IOException {
        JsonNode valore = nodo.get(campo);
        if (valore == null || valore.isNull() || !valore.isTextual() || valore.asText().trim().isEmpty()) {
            throw new IOException("Campo testuale mancante o non valido: " + campo + ".");
        }
        return valore.asText().trim();
    }

    private static int intero(JsonNode nodo, String campo) throws IOException {
        JsonNode valore = nodo.get(campo);
        if (valore == null || !valore.isIntegralNumber() || !valore.canConvertToInt()) {
            throw new IOException("Campo numerico non valido: " + campo + ".");
        }
        return valore.asInt();
    }

    private static void validaSerie(List<SerieRicorrente> serie, List<Prenotazione> prenotazioni) throws IOException {
        Map<UUID, List<Prenotazione>> occorrenze = new HashMap<>();
        for (Prenotazione prenotazione : prenotazioni) {
            if (prenotazione.getSerieId() != null) {
                occorrenze.computeIfAbsent(prenotazione.getSerieId(), id -> new ArrayList<>()).add(prenotazione);
            }
        }

        for (SerieRicorrente elemento : serie) {
            List<Prenotazione> collegate = occorrenze.get(elemento.getId());
            if (collegate == null || collegate.isEmpty()) throw new IOException("Serie senza occorrenze.");
            Prenotazione riferimento = collegate.get(0);
            for (Prenotazione prenotazione : collegate) {
                long giorni = ChronoUnit.DAYS.between(elemento.getDataInizio(), prenotazione.getData());
                if (prenotazione.getData().isBefore(elemento.getDataInizio())
                        || prenotazione.getData().isAfter(elemento.getDataTermine())
                        || giorni % 7 != 0) {
                    throw new IOException("Data di un'occorrenza non coerente con la serie.");
                }
                if (!chiave(prenotazione.getAula().getCodice()).equals(chiave(riferimento.getAula().getCodice()))
                        || !chiave(prenotazione.getDocente().getEmail()).equals(chiave(riferimento.getDocente().getEmail()))
                        || prenotazione.getTipoAttivita() != riferimento.getTipoAttivita()
                        || !prenotazione.getDenominazione().equals(riferimento.getDenominazione())
                        || !prenotazione.getOraInizio().equals(riferimento.getOraInizio())
                        || !prenotazione.getOraFine().equals(riferimento.getOraFine())) {
                    throw new IOException("I dati delle occorrenze della serie non sono uniformi.");
                }
            }
        }
    }

    /** Raggruppa per data e risorsa, poi controlla gli intervalli in ordine di inizio. */
    private static void validaConflitti(List<Prenotazione> prenotazioni) throws IOException {
        Map<LocalDate, Map<String, List<Prenotazione>>> perAula = new HashMap<>();
        Map<LocalDate, Map<String, List<Prenotazione>>> perDocente = new HashMap<>();
        for (Prenotazione prenotazione : prenotazioni) {
            raggruppa(perAula, prenotazione.getData(), chiave(prenotazione.getAula().getCodice()), prenotazione);
            raggruppa(perDocente, prenotazione.getData(), chiave(prenotazione.getDocente().getEmail()), prenotazione);
        }
        verificaGruppi(perAula);
        verificaGruppi(perDocente);
    }

    private static void raggruppa(Map<LocalDate, Map<String, List<Prenotazione>>> indice,
                                  LocalDate data, String risorsa, Prenotazione prenotazione) {
        indice.computeIfAbsent(data, chiaveData -> new HashMap<>())
                .computeIfAbsent(risorsa, chiaveRisorsa -> new ArrayList<>()).add(prenotazione);
    }

    private static void verificaGruppi(Map<LocalDate, Map<String, List<Prenotazione>>> indice) throws IOException {
        for (Map<String, List<Prenotazione>> giorno : indice.values()) {
            for (List<Prenotazione> gruppo : giorno.values()) {
                gruppo.sort((a, b) -> a.getOraInizio().compareTo(b.getOraInizio()));
                LocalTime fineMassima = null;
                for (Prenotazione prenotazione : gruppo) {
                    if (fineMassima != null && prenotazione.getOraInizio().isBefore(fineMassima)) {
                        throw new IOException("Prenotazioni in conflitto.");
                    }
                    if (fineMassima == null || prenotazione.getOraFine().isAfter(fineMassima)) {
                        fineMassima = prenotazione.getOraFine();
                    }
                }
            }
        }
    }

    /** Scrive lo snapshot in un temporaneo e sostituisce il file dopo il flush su disco. */
    @Override
    public void salva(ArchivioSnapshot snapshot) throws IOException {
        Path directory = file.getParent();
        Files.createDirectories(directory);
        String nomeTemp = file.getFileName().toString();
        if (nomeTemp.length() < 3) nomeTemp = (nomeTemp + "___").substring(0, 3);
        Path temporaneo = Files.createTempFile(directory, nomeTemp, ".tmp");
        try {
            byte[] contenuto = mapper.writeValueAsBytes(creaJson(snapshot));
            try (FileChannel canale = FileChannel.open(temporaneo, StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                ByteBuffer buffer = ByteBuffer.wrap(contenuto);
                while (buffer.hasRemaining()) canale.write(buffer);
                canale.force(true);
            }

            if (backupPendiente && Files.exists(file)) {
                Path backup = file.resolveSibling(file.getFileName().toString() + ".bak");
                Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
            }

            try {
                Files.move(temporaneo, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                throw new IOException("Il file system non supporta la sostituzione atomica dell'archivio.", ex);
            }
            backupPendiente = false;
        } finally {
            Files.deleteIfExists(temporaneo);
        }
    }

    private ObjectNode creaJson(ArchivioSnapshot snapshot) {
        ObjectNode root = mapper.createObjectNode();
        root.put("schemaVersion", 1);
        ArrayNode aule = root.putArray("aule");
        for (Aula aula : snapshot.getAule()) {
            ObjectNode nodo = aule.addObject();
            nodo.put("codice", aula.getCodice());
            nodo.put("nome", aula.getNome());
            nodo.put("edificio", aula.getEdificio());
            nodo.put("piano", aula.getPiano());
            nodo.put("capienza", aula.getCapienza());
        }
        ArrayNode docenti = root.putArray("docenti");
        for (Docente docente : snapshot.getDocenti()) {
            ObjectNode nodo = docenti.addObject();
            nodo.put("email", docente.getEmail());
            nodo.put("nome", docente.getNome());
            nodo.put("cognome", docente.getCognome());
        }
        ArrayNode serie = root.putArray("serieRicorrenti");
        for (SerieRicorrente elemento : snapshot.getSerie()) {
            ObjectNode nodo = serie.addObject();
            nodo.put("id", elemento.getId().toString());
            nodo.put("dataInizio", elemento.getDataInizio().toString());
            nodo.put("dataTermine", elemento.getDataTermine().toString());
        }
        ArrayNode prenotazioni = root.putArray("prenotazioni");
        for (Prenotazione prenotazione : snapshot.getPrenotazioni()) {
            ObjectNode nodo = prenotazioni.addObject();
            nodo.put("id", prenotazione.getId().toString());
            if (prenotazione.getSerieId() == null) nodo.putNull("serieId");
            else nodo.put("serieId", prenotazione.getSerieId().toString());
            nodo.put("codiceAula", prenotazione.getAula().getCodice());
            nodo.put("emailDocente", prenotazione.getDocente().getEmail());
            nodo.put("tipoAttivita", prenotazione.getTipoAttivita().name());
            nodo.put("denominazione", prenotazione.getDenominazione());
            nodo.put("data", prenotazione.getData().toString());
            nodo.put("oraInizio", prenotazione.getOraInizio().toString());
            nodo.put("oraFine", prenotazione.getOraFine().toString());
        }
        return root;
    }

    private static String chiave(String valore) { return valore.trim().toLowerCase(Locale.ROOT); }
}
