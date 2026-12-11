/**
 * @file ClassroomsArchiveManager.java
 * @brief Implementazione delle operazioni sulle aule.
 *
 * Esegue varie operazioni affinchè i dati rimangano coerenti
 * (unicità del codice, validazione, eliminazione a cascata delle prenotazioni)
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ClassroomsArchive;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;

import java.util.List;

public class ClassroomsArchiveManager implements ClassroomOperations {

    private final ClassroomsArchive archive;
    private final ReservationOperations resOps;

    /**
     * @brief Crea il manager.
     *
     * @pre archive e resOps non sono null.
     * @post Il manager è pronto all'uso.
     *
     * @param[in] archive Archivio in cui sono conservate le aule.
     * @param[in] resOps Operazioni sulle prenotazioni, usate per contare e rimuovere le prenotazioni di un'aula.
     */
    public ClassroomsArchiveManager(ClassroomsArchive archive, ReservationOperations resOps) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** {@inheritDoc} */
    @Override
    public List<Classroom> getClassrooms() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** {@inheritDoc} */
    @Override
    public List<Classroom> findClassrooms(String criterion, String value) throws InvalidDataException {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** {@inheritDoc} */
    @Override
    public void addClassroom(Classroom c) throws DuplicateKeyException, InvalidDataException {
    }

    /** {@inheritDoc} */
    @Override
    public void updateClassroom(int oldId, Classroom updated) throws DuplicateKeyException, EntityNotFoundException, InvalidDataException {
    }

    /** {@inheritDoc} */
    @Override
    public void deleteClassroom(int id) throws EntityNotFoundException {
    }

    /** {@inheritDoc} */
    @Override
    public int countReservationsOf(Classroom c) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
