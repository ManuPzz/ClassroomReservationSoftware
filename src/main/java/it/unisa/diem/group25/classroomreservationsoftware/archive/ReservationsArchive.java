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

import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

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
        this.storage = Objects.requireNonNull(storage,"Lo storage non può essere null");
        
        Collection<Reservation> reservationCollection = storage.load(Reservation.class);
        this.data = new TreeSet<>(reservationCollection);

        if (data.size() != reservationCollection.size()) {
            throw new CorruptedArchiveException("Prenotazioni duplicate nel file");
        }
    }

    /**
     * @brief Restituisce l'insieme delle prenotazioni.
     *
     * @return insieme delle prenotazioni registrate.
     *
     */
    @Override
    public Set<Reservation> getData() {
        return data;
    }

    /**
     * @brief Salva le prenotazioni sullo storage.
     *
     * @throws ArchiveException se la scrittura non va a buon fine.
     *
     */
    @Override
    public void save() throws ArchiveException {
        storage.save(Reservation.class, data);
    }
}
