/**
 * @file FileArchiveStorage.java
 * @brief Implementazione di ArchiveStorage basata su file.
 *
 * Seleziona il FileHandler corretto in base al tipo di entita' richiesto
 * e gli delega la lettura e la scrittura.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;
import java.util.Collection;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

/**
 * @brief Storage su file per docenti, aule e prenotazioni.
 */
public class FileArchiveStorage implements ArchiveStorage {

    private FileHandler<Teacher> teacherHandler;
    private FileHandler<Classroom> classroomHandler;
    private FileHandler<Reservation> reservationHandler;

    /**
     * @brief Costruisce lo storage con i gestori dei tre tipi di file.
     *
     * @pre Nessuno dei parametri e' null.
     *
     * @param[in] th gestore del file dei docenti.
     * @param[in] ch gestore del file delle aule.
     * @param[in] rh gestore del file delle prenotazioni.
     *
     */
    public FileArchiveStorage(FileHandler<Teacher> th,
                              FileHandler<Classroom> ch,
                              FileHandler<Reservation> rh) {
    }

    /**
     * @brief Carica le entita' del tipo indicato dal relativo file.
     *
     * @param[in] type classe delle entita' da caricare.
     *
     * @return la collezione delle entita' lette.
     *
     * @throws ArchiveException se il tipo non e' supportato o la lettura fallisce.
     *
     * @tparam T tipo delle entita'.
     *
     */
    @Override
    public <T> Collection<T> load(Class<T> type) throws ArchiveException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Salva le entita' del tipo indicato nel relativo file.
     *
     * @param[in] type classe delle entita' da salvare.
     * @param[in] data entita' da memorizzare.
     *
     * @throws ArchiveException se il tipo non e' supportato o la scrittura fallisce.
     *
     * @tparam T tipo delle entita'.
     *
     */
    @Override
    public <T> void save(Class<T> type, Collection<T> data) throws ArchiveException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
