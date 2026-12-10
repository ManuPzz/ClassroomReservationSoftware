/**
 * @file ReservationsArchive.java
 * @brief Archivio in memoria delle prenotazioni registrate.
 *
 * Mantiene le prenotazioni (una per ogni occorrenza) in un insieme
 * e ne delega la persistenza a un ArchiveStorage.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.util.Set;

import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;

/**
 * @brief Archivio delle prenotazioni.
 */
public class ReservationsArchive implements Archive<Set<Reservation>> {

    private Set<Reservation> data;
    private ArchiveStorage storage;

    /**
     * @brief Costruisce l'archivio e carica le prenotazioni dallo storage.
     *
     * @pre storage non e' null.
     * @post L'archivio contiene le prenotazioni lette dallo storage.
     *
     * @param[in] storage storage da cui leggere e su cui salvare i dati.
     *
     * @throws ArchiveException se il caricamento dei dati fallisce.
     *
     */
    public ReservationsArchive(ArchiveStorage storage) throws ArchiveException {
    }

    /**
     * @brief Restituisce l'insieme delle prenotazioni.
     *
     * @return insieme delle prenotazioni registrate.
     *
     */
    @Override
    public Set<Reservation> getData() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Salva le prenotazioni sullo storage.
     *
     * @throws ArchiveException se la scrittura non va a buon fine.
     *
     */
    @Override
    public void save() throws ArchiveException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
