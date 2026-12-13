/**
 * @file TeachersArchive.java
 * @brief Archivio in memoria dei docenti registrati.
 *
 * Mantiene i docenti in una mappa indicizzata per e-mail istituzionale
 * e ne delega la persistenza a un ArchiveStorage.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.util.HashMap;
import java.util.Collection;
import java.util.Objects;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

/**
 * @brief Archivio dei docenti, indicizzati per e-mail istituzionale.
 */
public class TeachersArchive implements Archive<Map<String, Teacher>> {

    private Map<String, Teacher> data;
    private ArchiveStorage storage;

    /**
     * @brief Costruisce l'archivio e carica i docenti dallo storage.
     *
     * @pre storage non e' null.
     * @post L'archivio contiene i docenti letti dallo storage.
     *
     * @param[in] storage storage da cui leggere e su cui salvare i dati.
     *
     * @throws ArchiveException se il caricamento dei dati fallisce.
     *
     */
    public TeachersArchive(ArchiveStorage storage) throws ArchiveException {
        
        this.storage = Objects.requireNonNull(storage,"Lo storage non può essere null");

        try {
            Collection<Teacher> teacherCollection = storage.load(Teacher.class); // Leggo il file e creo una collection di teacher
            this.data = new HashMap<>(teacherCollection.stream().collect(Collectors.toMap(
                Teacher::getMailAddr,      // chiave
                Function.identity() 
            ))); // Popolo una mappa usando la mail come chiave e e la collection<Teacher>
        } catch (IllegalStateException e) {
            throw new CorruptedArchiveException("Errore nel caricamento dei dati", e);
        }
    }

    /**
     * @brief Restituisce la mappa dei docenti.
     *
     * @return mappa dei docenti, con chiave l'e-mail istituzionale.
     *
     */
    @Override
    public Map<String, Teacher> getData() {
        return data;
    }

    /**
     * @brief Salva i docenti sullo storage.
     *
     * @throws ArchiveException se la scrittura non va a buon fine.
     *
     */
    @Override
    public void save() throws ArchiveException {
        storage.save(Teacher.class, data.values());
    }
}