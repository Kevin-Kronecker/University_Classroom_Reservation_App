package it.unisa.diem.se.universityclassroomreservationapp.model.prenotazioni;

/** Criteri facoltativi per filtrare le prenotazioni per aula e/o docente. */
public class FiltroPrenotazioni {
    private final String codiceAula;
    private final String emailDocente;

    /** Crea un filtro facoltativo per codice aula e/o e-mail docente. */
    public FiltroPrenotazioni(String codiceAula, String emailDocente) {
        this.codiceAula = vuoto(codiceAula);
        this.emailDocente = vuoto(emailDocente);
    }
    private static String vuoto(String valore) {
        return valore == null || valore.trim().isEmpty() ? null : valore.trim();
    }
    /** Restituisce il criterio sul codice aula. */
    public String getCodiceAula() { return codiceAula; }
    /** Restituisce il criterio sull’e-mail del docente. */
    public String getEmailDocente() { return emailDocente; }
}
