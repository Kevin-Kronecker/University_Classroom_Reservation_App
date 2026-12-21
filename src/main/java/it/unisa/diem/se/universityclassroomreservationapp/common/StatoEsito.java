package it.unisa.diem.se.universityclassroomreservationapp.common;

/** Stati possibili di un'operazione applicativa. */
public enum StatoEsito {
    SUCCESSO,
    VALIDAZIONE_FALLITA,
    DUPLICATO,
    CONFLITTO,
    CANCELLAZIONE_BLOCCATA,
    NON_TROVATO,
    ERRORE_PERSISTENZA
}
