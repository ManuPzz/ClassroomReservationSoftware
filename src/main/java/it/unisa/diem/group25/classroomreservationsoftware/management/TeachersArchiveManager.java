/**
 * @file TeachersArchiveManager.java
 * @brief Implementazione delle operazioni sui docenti.
 *
 * Applica le regole di business (unicità dell'e-mail, validazione, eliminazione
 * a cascata delle prenotazioni) e delega la persistenza a TeachersArchive.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;
import it.unisa.diem.group25.classroomreservationsoftware.archive.TeachersArchive;

import java.util.List;

public class TeachersArchiveManager implements TeacherOperations {

    private final TeachersArchive archive;
    private final ReservationOperations resOps;

    /**
     * @brief Crea il manager.
     *
     * @pre archive e resOps non sono null.
     * @post Il manager è pronto all'uso.
     *
     * @param[in] archive Archivio in cui sono conservati i docenti.
     * @param[in] resOps Operazioni sulle prenotazioni, usate per contare e rimuovere le prenotazioni di un docente.
     */
    public TeachersArchiveManager(TeachersArchive archive, ReservationOperations resOps) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** {@inheritDoc} */
    @Override
    public List<Teacher> getTeachers() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** {@inheritDoc} */
    @Override
    public List<Teacher> findTeachers(String criterion, String value) throws InvalidDataException {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** {@inheritDoc} */
    @Override
    public void addTeacher(Teacher t) throws DuplicateKeyException, InvalidDataException {
    }

    /** {@inheritDoc} */
    @Override
    public void updateTeacher(String oldEmail, Teacher updated) throws DuplicateKeyException, EntityNotFoundException, InvalidDataException {
    }

    /** {@inheritDoc} */
    @Override
    public void deleteTeacher(String email) throws EntityNotFoundException {
    }

    /** {@inheritDoc} */
    @Override
    public int countReservationsOf(Teacher t) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
