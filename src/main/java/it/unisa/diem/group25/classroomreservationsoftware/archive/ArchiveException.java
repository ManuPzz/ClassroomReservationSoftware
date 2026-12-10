/**
 * @file ArchiveException.java
 * @brief Eccezione base per gli errori di persistenza dell'archivio.
 *
 * Radice della gerarchia delle eccezioni sollevate dal package archive
 * per errori di lettura, scrittura, corruzione dei dati e backup.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

/**
 * @brief Eccezione generica per gli errori di persistenza.
 */
public class ArchiveException extends Exception {

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message descrizione dell'errore.
     *
     */
    public ArchiveException(String message) {
        super(message);
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio e la causa originaria.
     *
     * @param[in] message descrizione dell'errore.
     * @param[in] cause eccezione che ha causato l'errore.
     *
     */
    public ArchiveException(String message, Throwable cause) {
        super(message, cause);
    }
}
