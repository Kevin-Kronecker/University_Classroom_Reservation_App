package it.unisa.diem.se.universityclassroomreservationapp.common;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Funzioni condivise per la validazione degli orari nel formato HH:mm. */
public final class Orari {
    private static final DateTimeFormatter FORMATO = new DateTimeFormatterBuilder()
            .appendPattern("HH:mm")
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private Orari() { }

    /** Legge un orario solo se è scritto esattamente nel formato HH:mm. */
    public static LocalTime parse(String valore) {
        if (valore == null || !valore.matches("(?:[01]\\d|2[0-3]):[0-5]\\d")) {
            throw new IllegalArgumentException("Orario: usare il formato HH:mm, ad esempio 09:00.");
        }
        return LocalTime.parse(valore, FORMATO);
    }

    /** Verifica che l'orario non contenga secondi o nanosecondi. */
    public static boolean valido(LocalTime valore) {
        return valore != null && valore.getSecond() == 0 && valore.getNano() == 0;
    }
}
