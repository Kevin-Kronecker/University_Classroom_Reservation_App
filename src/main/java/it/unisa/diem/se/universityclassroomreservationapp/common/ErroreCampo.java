package it.unisa.diem.se.universityclassroomreservationapp.common;

/** Rappresenta un errore di validazione associato a un campo. */
public class ErroreCampo {
    private final String campo;
    private final String messaggio;

    /** Crea un errore indicando il campo e la causa. */
    public ErroreCampo(String campo, String messaggio) {
        this.campo = campo;
        this.messaggio = messaggio;
    }

    /** Restituisce il nome del campo non valido. */
    public String getCampo() { return campo; }
    /** Restituisce la descrizione dell’errore. */
    public String getMessaggio() { return messaggio; }

    @Override
    public String toString() { return campo + ": " + messaggio; }
}
