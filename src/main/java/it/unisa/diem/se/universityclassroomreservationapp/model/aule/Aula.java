package it.unisa.diem.se.universityclassroomreservationapp.model.aule;

/** Rappresenta un'aula, identificata da un codice non modificabile. */
public class Aula {
    private final String codice;
    private final String nome;
    private final String edificio;
    private final int piano;
    private final int capienza;

    /** Crea un’aula controllando i campi obbligatori e la capienza. */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = obbligatorio(codice, "Codice");
        this.nome = obbligatorio(nome, "Nome");
        this.edificio = obbligatorio(edificio, "Edificio");
        if (capienza <= 0) {
            throw new IllegalArgumentException("Capienza: inserire un intero maggiore di zero.");
        }
        this.piano = piano;
        this.capienza = capienza;
    }

    private static String obbligatorio(String valore, String campo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + ": campo obbligatorio.");
        }
        return valore.trim();
    }

    /** Restituisce il codice identificativo dell’aula. */
    public String getCodice() { return codice; }
    /** Restituisce il nome dell’aula. */
    public String getNome() { return nome; }
    /** Restituisce l’edificio in cui si trova l’aula. */
    public String getEdificio() { return edificio; }
    /** Restituisce il piano dell’aula. */
    public int getPiano() { return piano; }
    /** Restituisce il numero massimo di persone ammesse. */
    public int getCapienza() { return capienza; }

    @Override
    public String toString() { return codice + " - " + nome + " (" + edificio + ")"; }
}
