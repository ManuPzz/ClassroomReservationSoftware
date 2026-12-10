/**
 * @file InvalidDataException.java
 * @brief Eccezione per dati non validi.
 *
 * Viene sollevata quando i dati ricevuti non rispettano i vincoli di coerenza (campi mancanti, formato errato, intervalli orari incoerenti, riferimenti a docenti o aule non registrati).
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

public class InvalidDataException extends ManagementException {

    /**
     * @brief Crea l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message Descrizione del dato non valido.
     */
    public InvalidDataException(String message) {
        super(message);
    }
}
