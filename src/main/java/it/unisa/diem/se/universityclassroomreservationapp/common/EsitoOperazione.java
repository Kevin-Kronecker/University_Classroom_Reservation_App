package it.unisa.diem.se.universityclassroomreservationapp.common;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Esito restituito dai gestori dopo un'operazione applicativa. */
public class EsitoOperazione<T> {
    private final StatoEsito stato;
    private final T valore;
    private final List<ErroreCampo> errori;
    private final List<LocalDate> dateInConflitto;
    private final Integer prenotazioniBloccanti;
    private final String messaggio;

    private EsitoOperazione(StatoEsito stato, T valore, List<ErroreCampo> errori,
                            List<LocalDate> dateInConflitto, Integer prenotazioniBloccanti,
                            String messaggio) {
        this.stato = stato;
        this.valore = valore;
        this.errori = Collections.unmodifiableList(new ArrayList<>(errori));
        this.dateInConflitto = Collections.unmodifiableList(new ArrayList<>(dateInConflitto));
        this.prenotazioniBloccanti = prenotazioniBloccanti;
        this.messaggio = messaggio;
    }

    /** Crea un esito positivo con il valore restituito dal servizio. */
    public static <T> EsitoOperazione<T> ok(T valore) {
        return new EsitoOperazione<>(StatoEsito.SUCCESSO, valore, List.of(), List.of(), null,
                "Operazione completata.");
    }

    /** Crea un esito negativo con stato e messaggio. */
    public static <T> EsitoOperazione<T> errore(StatoEsito stato, String messaggio) {
        return new EsitoOperazione<>(stato, null, List.of(), List.of(), null, messaggio);
    }

    /** Crea un errore che identifica il campo da correggere. */
    public static <T> EsitoOperazione<T> erroreCampo(StatoEsito stato, String campo, String messaggio) {
        return new EsitoOperazione<>(stato, null,
                List.of(new ErroreCampo(campo, messaggio)), List.of(), null, messaggio);
    }

    /** Crea un esito di conflitto indicando le date interessate. */
    public static <T> EsitoOperazione<T> conflitti(List<LocalDate> date) {
        return new EsitoOperazione<>(StatoEsito.CONFLITTO, null, List.of(), date, null,
                "Sono presenti conflitti nelle date indicate.");
    }

    /** Crea un esito di cancellazione bloccata indicando i riferimenti esistenti. */
    public static <T> EsitoOperazione<T> bloccata(int numero) {
        return new EsitoOperazione<>(StatoEsito.CANCELLAZIONE_BLOCCATA, null, List.of(),
                List.of(), numero, "Impossibile eliminare: sono collegate " + numero + " prenotazioni.");
    }

    /** Restituisce lo stato dell’operazione. */
    public StatoEsito getStato() { return stato; }
    /** Restituisce il valore prodotto, oppure {@code null} in caso di errore. */
    public T getValore() { return valore; }
    /** Restituisce gli errori associati ai singoli campi. */
    public List<ErroreCampo> getErrori() { return errori; }
    /** Restituisce le date nelle quali è stato rilevato un conflitto. */
    public List<LocalDate> getDateInConflitto() { return dateInConflitto; }
    /** Restituisce il numero di prenotazioni che impediscono la cancellazione, se presente. */
    public Integer getPrenotazioniBloccanti() { return prenotazioniBloccanti; }

    /** Restituisce il messaggio completo, includendo il nome del campo se presente. */
    public String getMessaggio() {
        if (!errori.isEmpty()) {
            StringBuilder risultato = new StringBuilder();
            for (ErroreCampo errore : errori) {
                if (risultato.length() > 0) risultato.append("\n");
                risultato.append(errore);
            }
            return risultato.toString();
        }
        if (stato == StatoEsito.CONFLITTO && !dateInConflitto.isEmpty()) {
            return messaggio + " Date: " + dateInConflitto;
        }
        return messaggio;
    }

    /** Indica se l’operazione è terminata correttamente. */
    public boolean isSuccesso() { return stato == StatoEsito.SUCCESSO; }
}
