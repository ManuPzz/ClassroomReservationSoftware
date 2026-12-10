/**
 * @file EntityNotFoundException.java
 * @brief Eccezione per entità non presente nell'archivio.
 *
 * Viene sollevata quando l'operazione richiede un docente, un'aula o una prenotazione che non esiste.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

public class EntityNotFoundException extends ManagementException {

    /**
     * @brief Crea l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message Descrizione dell'entità cercata e non trovata.
     */
    public EntityNotFoundException(String message) {
        super(message);
    }
}
