package it.unisa.diem.se.universityclassroomreservationapp.model.docenti;

/** Rappresenta un docente, identificato da un'e-mail non modificabile. */
public class Docente {
    private final String email;
    private final String nome;
    private final String cognome;

    /** Crea un docente verificando e-mail, nome e cognome. */
    public Docente(String email, String nome, String cognome) {
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("E-mail: inserire un indirizzo sintatticamente valido.");
        }
        this.email = email.trim();
        this.nome = obbligatorio(nome, "Nome");
        this.cognome = obbligatorio(cognome, "Cognome");
    }

    private static String obbligatorio(String valore, String campo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + ": campo obbligatorio.");
        }
        return valore.trim();
    }

    /** Restituisce l’e-mail identificativa del docente. */
    public String getEmail() { return email; }
    /** Restituisce il nome del docente. */
    public String getNome() { return nome; }
    /** Restituisce il cognome del docente. */
    public String getCognome() { return cognome; }

    @Override
    public String toString() { return nome + " " + cognome + " (" + email + ")"; }
}
