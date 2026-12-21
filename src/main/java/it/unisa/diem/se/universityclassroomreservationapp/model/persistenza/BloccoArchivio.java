package it.unisa.diem.se.universityclassroomreservationapp.model.persistenza;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Mantiene un blocco sul file dell'archivio per impedire due avvii contemporanei. */
public final class BloccoArchivio implements AutoCloseable {
    private final FileChannel canale;
    private final FileLock blocco;

    /**
     * Prova a riservare l'archivio indicato. Il blocco resta attivo fino a {@link #close()}.
     *
     * @param archivio percorso del file JSON utilizzato dall'applicazione
     * @throws IOException se l'archivio è già utilizzato da un'altra istanza
     */
    public BloccoArchivio(Path archivio) throws IOException {
        if (archivio == null) {
            throw new IllegalArgumentException("Percorso archivio obbligatorio.");
        }
        Path percorso = archivio.toAbsolutePath().normalize();
        Path fileBlocco = percorso.resolveSibling(percorso.getFileName().toString() + ".lock");
        Files.createDirectories(fileBlocco.getParent());

        FileChannel aperto = FileChannel.open(fileBlocco,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        FileLock ottenuto;
        try {
            try {
                ottenuto = aperto.tryLock();
            } catch (OverlappingFileLockException ex) {
                throw new IOException("L'applicazione è già aperta su questo archivio.", ex);
            }
            if (ottenuto == null) {
                throw new IOException("L'applicazione è già aperta su questo archivio.");
            }
        } catch (IOException | RuntimeException ex) {
            aperto.close();
            throw ex;
        }
        this.canale = aperto;
        this.blocco = ottenuto;
    }

    /** Rilascia il blocco quando l'applicazione viene chiusa. */
    @Override
    public void close() throws IOException {
        try {
            if (blocco.isValid()) {
                blocco.release();
            }
        } finally {
            canale.close();
        }
    }
}
