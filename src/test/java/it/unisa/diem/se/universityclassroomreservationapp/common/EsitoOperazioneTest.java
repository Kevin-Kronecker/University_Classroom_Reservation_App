package it.unisa.diem.se.universityclassroomreservationapp.common;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class EsitoOperazioneTest {
    @Test void riportaCampoEStatoDellErrore() {
        EsitoOperazione<Void> esito = EsitoOperazione.erroreCampo(
                StatoEsito.VALIDAZIONE_FALLITA, "Capienza", "deve essere positiva.");
        assertFalse(esito.isSuccesso());
        assertEquals(StatoEsito.VALIDAZIONE_FALLITA, esito.getStato());
        assertEquals("Capienza: deve essere positiva.", esito.getMessaggio());
        assertEquals(1, esito.getErrori().size());
    }
}
