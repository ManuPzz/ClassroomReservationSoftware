/**
 * @file ClassroomFileHandler.java
 * @brief Gestore del file di testo dei aule.
 *
 * Definisce il formato di una riga per l'entita' Classroom.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.nio.file.Path;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;

/**
 * @brief Gestore di file testuali per l'entita' Classroom.
 */
public class ClassroomFileHandler extends TextFileHandler<Classroom> {

    /**
     * @brief Costruisce il gestore per il file indicato.
     *
     * @pre path non e' null.
     *
     * @param[in] path percorso del file dei aule.
     *
     */
    public ClassroomFileHandler(Path path) {
        super(path);
    }

    /**
     * @brief Converte una riga di testo in un oggetto Classroom.
     *
     * @param[in] line riga letta dal file.
     *
     * @return l'oggetto Classroom corrispondente.
     *
     * @throws IllegalArgumentException se la riga non rispetta il formato atteso.
     *
     */
    @Override
    protected Classroom parse(String line) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Converte un oggetto Classroom nella riga di testo da scrivere.
     *
     * @param[in] item entita' da convertire.
     *
     * @return la riga di testo corrispondente.
     *
     */
    @Override
    protected String format(Classroom item) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
