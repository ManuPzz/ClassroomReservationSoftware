/**
 * @file CorruptedArchiveException.java
 * @brief Archivio corrotto o con contenuto non valido.
 *
 * Sollevata quando il contenuto di un file non rispetta il formato atteso.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

/**
 * @brief Archivio corrotto o con contenuto non valido.
 */
public class CorruptedArchiveException extends ArchiveException {

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message descrizione dell'errore.
     *
     */
    public CorruptedArchiveException(String message) {
        super(message);
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio e la causa originaria.
     *
     * @param[in] message descrizione dell'errore.
     * @param[in] cause eccezione che ha causato l'errore.
     *
     */
    public CorruptedArchiveException(String message, Throwable cause) {
        super(message, cause);
    }
}
