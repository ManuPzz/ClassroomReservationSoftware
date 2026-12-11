/**
 * @file ReservationFileHandler.java
 * @brief Gestore del file di testo dei prenotazioni.
 *
 * Definisce il formato di una riga per l'entita' Reservation.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.nio.file.Path;

import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;

/**
 * @brief Gestore di file testuali per l'entita' Reservation.
 */
public class ReservationFileHandler extends TextFileHandler<Reservation> {

    /**
     * @brief Costruisce il gestore per il file indicato.
     *
     * @pre path non e' null.
     *
     * @param[in] path percorso del file dei prenotazioni.
     *
     */
    public ReservationFileHandler(Path path) {
        super(path);
    }

    /**
     * @brief Converte una riga di testo in un oggetto Reservation.
     *
     * @param[in] line riga letta dal file.
     *
     * @return l'oggetto Reservation corrispondente.
     *
     * @throws IllegalArgumentException se la riga non rispetta il formato atteso.
     *
     */
    @Override
    protected Reservation parse(String line) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Converte un oggetto Reservation nella riga di testo da scrivere.
     *
     * @param[in] item entita' da convertire.
     *
     * @return la riga di testo corrispondente.
     *
     */
    @Override
    protected String format(Reservation item) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
