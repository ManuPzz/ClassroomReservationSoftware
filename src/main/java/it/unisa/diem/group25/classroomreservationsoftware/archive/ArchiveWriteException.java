/**
 * @file ArchiveWriteException.java
 * @brief Errore di scrittura dei dati nell'archivio su file.
 *
 * Sollevata quando un file non puo' essere creato o scritto.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

/**
 * @brief Errore di scrittura dei dati nell'archivio su file.
 */
public class ArchiveWriteException extends ArchiveException {

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message descrizione dell'errore.
     *
     */
    public ArchiveWriteException(String message) {
        super(message);
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio e la causa originaria.
     *
     * @param[in] message descrizione dell'errore.
     * @param[in] cause eccezione che ha causato l'errore.
     *
     */
    public ArchiveWriteException(String message, Throwable cause) {
        super(message, cause);
    }
}
