/**
 * @file FileHandler.java
 * @brief Interfaccia per la lettura e scrittura di un tipo di entita' su file.
 *
 * Ogni implementazione conosce il formato di file di una sola entita'.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.util.Collection;

/**
 * @brief Contratto di lettura e scrittura di una collezione di entita'.
 *
 * @tparam T tipo di entita' gestita.
 */
public interface FileHandler<T> {

    /**
     * @brief Legge tutte le entita' dal file.
     *
     * @return la collezione delle entita' lette.
     *
     * @throws ArchiveException se la lettura fallisce o il contenuto non e' valido.
     *
     */
    Collection<T> read() throws ArchiveException;

    /**
     * @brief Scrive tutte le entita' sul file.
     *
     * @param[in] items entita' da scrivere.
     *
     * @throws ArchiveException se la scrittura fallisce.
     *
     */
    void write(Collection<T> items) throws ArchiveException;
}
