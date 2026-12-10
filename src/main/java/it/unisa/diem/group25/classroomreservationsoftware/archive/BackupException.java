/**
 * @file BackupException.java
 * @brief Errore durante la creazione o il ripristino del backup.
 *
 * Sollevata quando la copia di backup non puo' essere creata, verificata o ripristinata.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

/**
 * @brief Errore durante la creazione o il ripristino del backup.
 */
public class BackupException extends ArchiveException {

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message descrizione dell'errore.
     *
     */
    public BackupException(String message) {
        super(message);
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio e la causa originaria.
     *
     * @param[in] message descrizione dell'errore.
     * @param[in] cause eccezione che ha causato l'errore.
     *
     */
    public BackupException(String message, Throwable cause) {
        super(message, cause);
    }
}
