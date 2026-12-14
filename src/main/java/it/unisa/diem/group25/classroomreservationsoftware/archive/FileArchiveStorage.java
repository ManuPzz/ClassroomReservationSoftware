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
import java.util.Objects;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

/**
 * @brief Storage su file per docenti, aule e prenotazioni.
 */
public class FileArchiveStorage implements ArchiveStorage {

    private final FileHandler<Teacher> th;
    private final FileHandler<Classroom> ch;
    private final FileHandler<Reservation> rh;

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
    public FileArchiveStorage(FileHandler<Teacher> th, FileHandler<Classroom> ch, FileHandler<Reservation> rh) {
        this.th = Objects.requireNonNull(th, "Il gestore del file dei docenti non può essere null");
        this.ch = Objects.requireNonNull(ch, "Il gestore del file delle aule non può essere null");
        this.rh = Objects.requireNonNull(rh, "Il gestore del file delle prenotazioni non può essere null");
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
    @SuppressWarnings("unchecked")
    public <T> Collection<T> load(Class<T> type) throws ArchiveException {
        // I cast sono sicuri: in ogni ramo T coincide con il tipo dell'handler scelto.
        if (type.equals(Teacher.class)) {
            return (Collection<T>) th.read();
        } else if (type.equals(Classroom.class)) {
            return (Collection<T>) ch.read();
        } else if (type.equals(Reservation.class)) {
            return (Collection<T>) rh.read();
        } else {
            throw new ArchiveException("Tipo non supportato: " + type.getName());
        }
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
    @SuppressWarnings("unchecked")
    public <T> void save(Class<T> type, Collection<T> data) throws ArchiveException {
        // I cast sono sicuri: in ogni ramo T coincide con il tipo dell'handler scelto.
        if (type.equals(Teacher.class)) {
            th.write((Collection<Teacher>) data);
        } else if (type.equals(Classroom.class)) {
            ch.write((Collection<Classroom>) data);
        } else if (type.equals(Reservation.class)) {
            rh.write((Collection<Reservation>) data);
        } else {
            throw new ArchiveException("Tipo non supportato: " + type.getName());
        }
    }
}
