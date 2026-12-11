/**
 * @file TextFileHandler.java
 * @brief Gestore astratto di file di testo, una entita' per riga.
 *
 * Implementa la lettura e la scrittura riga per riga (Template Method)
 * e delega alle sottoclassi la conversione tra riga ed entita'.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.nio.file.Path;
import java.util.Collection;

/**
 * @brief Classe base dei gestori di file testuali.
 *
 * @tparam T tipo di entita' gestita.
 */
public abstract class TextFileHandler<T> implements FileHandler<T> {

    private Path path;

    /**
     * @brief Costruisce il gestore per il file indicato.
     *
     * @pre path non e' null.
     *
     * @param[in] path percorso del file di testo.
     *
     */
    protected TextFileHandler(Path path) {
    }

    /**
     * @brief Legge il file e converte ogni riga in una entita'.
     *
     * @return la collezione delle entita' lette.
     *
     * @throws ArchiveException se il file non e' leggibile o una riga non e' valida.
     *
     */
    @Override
    public Collection<T> read() throws ArchiveException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Scrive le entita' sul file, una per riga.
     *
     * @post Il file contiene esattamente le entita' passate.
     *
     * @param[in] items entita' da scrivere.
     *
     * @throws ArchiveException se la scrittura non va a buon fine.
     *
     */
    @Override
    public void write(Collection<T> items) throws ArchiveException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Converte una riga di testo in una entita'.
     *
     * @param[in] line riga letta dal file.
     *
     * @return l'entita' corrispondente alla riga.
     *
     * @throws IllegalArgumentException se la riga non rispetta il formato atteso.
     *
     */
    protected abstract T parse(String line);

    /**
     * @brief Converte una entita' nella riga di testo da scrivere.
     *
     * @param[in] item entita' da convertire.
     *
     * @return la riga di testo corrispondente.
     *
     */
    protected abstract String format(T item);
}
