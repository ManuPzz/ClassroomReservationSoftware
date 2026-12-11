/**
 * @file DuplicateKeyException.java
 * @brief Eccezione per chiave già presente nell'archivio.
 *
 * Viene sollevata quando si inserisce (o si modifica) un docente o un'aula usando un identificativo già assegnato.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

public class DuplicateKeyException extends ManagementException {

    /**
     * @brief Crea l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message Descrizione del conflitto (es. e-mail o codice aula già esistente).
     */
    public DuplicateKeyException(String message) {
        super(message);
    }
}
