/**
 * @file ReservationOverlapException.java
 * @brief Eccezione per prenotazioni sovrapposte.
 *
 * Viene sollevata quando una nuova prenotazione (o una delle sue occorrenze) occupa un'aula già prenotata oppure impegna un docente già presente in un'altra aula nella stessa fascia oraria.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

public class ReservationOverlapException extends ManagementException {

    /**
     * @brief Crea l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message Descrizione del conflitto rilevato.
     */
    public ReservationOverlapException(String message) {
        super(message);
    }
}
