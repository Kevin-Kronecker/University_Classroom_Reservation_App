package it.unisa.diem.se.universityclassroomreservationapp.model.aule;

/** Criteri facoltativi per la ricerca delle aule. */
public class FiltroAule {
    private final String nome;
    private final String codice;
    private final Integer capienzaMinima;

    /** Crea un filtro; i valori null o vuoti non vengono applicati. */
    public FiltroAule(String nome, String codice, Integer capienzaMinima) {
        if (capienzaMinima != null && capienzaMinima <= 0) {
            throw new IllegalArgumentException("Capienza minima: inserire un intero maggiore di zero.");
        }
        this.nome = vuoto(nome);
        this.codice = vuoto(codice);
        this.capienzaMinima = capienzaMinima;
    }

    private static String vuoto(String valore) {
        return valore == null || valore.trim().isEmpty() ? null : valore.trim();
    }
    /** Restituisce il criterio sul nome. */
    public String getNome() { return nome; }
    /** Restituisce il criterio sul codice. */
    public String getCodice() { return codice; }
    /** Restituisce la capienza minima inclusiva. */
    public Integer getCapienzaMinima() { return capienzaMinima; }
}
