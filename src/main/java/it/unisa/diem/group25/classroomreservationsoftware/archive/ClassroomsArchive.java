/**
 * @file ClassroomsArchive.java
 * @brief Archivio in memoria delle aule registrate.
 *
 * Mantiene le aule in una mappa indicizzata per codice identificativo
 * e ne delega la persistenza a un ArchiveStorage.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.util.Map;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;

/**
 * @brief Archivio delle aule, indicizzate per codice identificativo.
 */
public class ClassroomsArchive implements Archive<Map<Integer, Classroom>> {

    private Map<Integer, Classroom> data;
    private ArchiveStorage storage;

    /**
     * @brief Costruisce l'archivio e carica le aule dallo storage.
     *
     * @pre storage non e' null.
     * @post L'archivio contiene le aule lette dallo storage.
     *
     * @param[in] storage storage da cui leggere e su cui salvare i dati.
     *
     * @throws ArchiveException se il caricamento dei dati fallisce.
     *
     */
    public ClassroomsArchive(ArchiveStorage storage) throws ArchiveException {
    }

    /**
     * @brief Restituisce la mappa delle aule.
     *
     * @return mappa delle aule, con chiave il codice identificativo.
     *
     */
    @Override
    public Map<Integer, Classroom> getData() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Salva le aule sullo storage.
     *
     * @throws ArchiveException se la scrittura non va a buon fine.
     *
     */
    @Override
    public void save() throws ArchiveException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
