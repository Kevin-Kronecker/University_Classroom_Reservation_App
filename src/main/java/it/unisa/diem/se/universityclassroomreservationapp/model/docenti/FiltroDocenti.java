package it.unisa.diem.se.universityclassroomreservationapp.model.docenti;

/** Criteri facoltativi per la ricerca dei docenti. */
public class FiltroDocenti {
    private final String cognome;
    private final String email;

    /** Crea un filtro con criteri facoltativi per cognome ed e-mail. */
    public FiltroDocenti(String cognome, String email) {
        this.cognome = vuoto(cognome);
        this.email = vuoto(email);
    }
    private static String vuoto(String valore) {
        return valore == null || valore.trim().isEmpty() ? null : valore.trim();
    }
    /** Restituisce il criterio sul cognome. */
    public String getCognome() { return cognome; }
    /** Restituisce il criterio sull’e-mail. */
    public String getEmail() { return email; }
}
