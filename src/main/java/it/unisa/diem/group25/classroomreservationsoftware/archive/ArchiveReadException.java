/**
 * @file ArchiveReadException.java
 * @brief Errore di lettura dei dati dall'archivio su file.
 *
 * Sollevata quando un file non puo' essere aperto o letto.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

/**
 * @brief Errore di lettura dei dati dall'archivio su file.
 */
public class ArchiveReadException extends ArchiveException {

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message descrizione dell'errore.
     *
     */
    public ArchiveReadException(String message) {
        super(message);
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio e la causa originaria.
     *
     * @param[in] message descrizione dell'errore.
     * @param[in] cause eccezione che ha causato l'errore.
     *
     */
    public ArchiveReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
