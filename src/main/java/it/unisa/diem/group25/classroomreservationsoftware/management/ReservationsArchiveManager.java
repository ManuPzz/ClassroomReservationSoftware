/**
 * @file ReservationsArchiveManager.java
 * @brief Implementazione delle operazioni sulle prenotazioni.
 *
 * Contiene la logica più delicata del sistema: controllo delle sovrapposizioni
 * (per aula e per docente), generazione delle occorrenze di una serie ricorrente
 * e calcolo delle aule libere.
 *
 * Per verificare che aule e docenti citati in una prenotazione esistano, e per
 * elencare le aule libere, il manager legge direttamente gli archivi di aule e
 * docenti invece di passare dai rispettivi manager: in questo modo si evita una
 * dipendenza circolare, perché i manager di docenti e aule usano a loro volta
 * ReservationOperations.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ReservationsArchiveManager implements ReservationOperations {

    private final ReservationsArchive archive;
    private final ClassroomsArchive classroomsArchive;
    private final TeachersArchive teachersArchive;

    /**
     * @brief Crea il manager.
     *
     * @pre Nessun parametro è null.
     * @post Il manager è pronto all'uso.
     *
     * @param[in] archive Archivio delle prenotazioni.
     * @param[in] classroomsArchive Archivio delle aule (sola lettura).
     * @param[in] teachersArchive Archivio dei docenti (sola lettura).
     */
    public ReservationsArchiveManager(ReservationsArchive archive, ClassroomsArchive classroomsArchive, TeachersArchive teachersArchive) {
    }

    /** {@inheritDoc} */
    @Override
    public List<Reservation> getReservations() {
    }

    /** {@inheritDoc} */
    @Override
    public List<Reservation> findReservations(Classroom classroom, Teacher teacher) {
    }

    /** {@inheritDoc} */
    @Override
    public void addReservation(Reservation r) throws ReservationOverlapException, InvalidDataException {
    }

    /** {@inheritDoc} */
    @Override
    public void deleteReservation(int id) throws EntityNotFoundException {
    }

    /** {@inheritDoc} */
    @Override
    public void deleteRecurringReservations(int groupId, LocalDate fromDate) {
    }

    /** {@inheritDoc} */
    @Override
    public List<Classroom> getFreeClassrooms(LocalDate date, LocalTime start, LocalTime end) throws InvalidDataException{
    }
}
