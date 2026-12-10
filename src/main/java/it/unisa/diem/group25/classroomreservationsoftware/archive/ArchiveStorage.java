/**
 * @file ArchiveStorage.java
 * @brief Interfaccia di accesso al supporto di memorizzazione.
 *
 * Astrae la modalita' di memorizzazione dei dati, in modo che gli
 * archivi non dipendano dal formato o dal supporto utilizzato.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.util.Collection;

/**
 * @brief Contratto per il caricamento e il salvataggio delle entita'.
 */
public interface ArchiveStorage {

    /**
     * @brief Carica tutte le entita' del tipo indicato.
     *
     * @pre type e' uno dei tipi gestiti (Teacher, Classroom, Reservation).
     *
     * @param[in] type classe delle entita' da caricare.
     *
     * @return la collezione delle entita' lette.
     *
     * @throws ArchiveException se la lettura fallisce o i dati non sono validi.
     *
     * @tparam T tipo delle entita'.
     *
     */
    <T> Collection<T> load(Class<T> type) throws ArchiveException;

    /**
     * @brief Salva tutte le entita' del tipo indicato.
     *
     * @pre type e' uno dei tipi gestiti (Teacher, Classroom, Reservation).
     * @post Il contenuto memorizzato per type coincide con data.
     *
     * @param[in] type classe delle entita' da salvare.
     * @param[in] data entita' da memorizzare.
     *
     * @throws ArchiveException se la scrittura fallisce.
     *
     * @tparam T tipo delle entita'.
     *
     */
    <T> void save(Class<T> type, Collection<T> data) throws ArchiveException;
}
