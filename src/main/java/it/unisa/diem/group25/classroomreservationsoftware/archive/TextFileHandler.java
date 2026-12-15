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

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.io.FileOutputStream; 
import java.io.OutputStreamWriter;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;

/**
 * @brief Classe base dei gestori di file testuali.
 *
 * @tparam T tipo di entita' gestita.
 */
public abstract class TextFileHandler<T> implements FileHandler<T> {

    private final Path path;

    /**
     * @brief Costruisce il gestore per il file indicato.
     *
     * @pre path non e' null.
     *
     * @param[in] path percorso del file di testo.
     *
     */
    protected TextFileHandler(Path path) {
        this.path = Objects.requireNonNull(path, "path non può essere null");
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
        Collection<T> items = new ArrayList<>();
        String line;
        boolean firstLine = true;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    // Il BOM UTF-8 (\uFEFF) puo' essere aggiunto da alcuni editor di Windows
                    if (line.startsWith("\uFEFF")) {
                        line = line.substring(1);
                    }
                    firstLine = false;
                }
            
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                try {
                    items.add(parse(line));
                } catch (IllegalArgumentException e) {
                    throw new CorruptedArchiveException("Archivio corrotto!", e);
                }
            }
        } catch (IOException e) {
            throw new ArchiveReadException("Errore di lettura", e);
        }

        return items;
    }
    /**
     * @brief Scrive le entita' sul file, una per riga.
     *
     * @post Il file contiene esattamente le entita' passate.
     *
     * @param[in] items entita' da scrivere.
     *
     * @throws ArchiveWriteException se la scrittura non va a buon fine.
     *
     */
    @Override
    public void write(Collection<T> items) throws ArchiveWriteException {
        Path tmp = path.resolveSibling(path.getFileName() + ".tmp"); // Creo un file temporaneo per evitare errori durante la scrittura del write

        try {
            try (FileOutputStream out = new FileOutputStream(tmp.toFile());
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
                    for (T item : items) {
                        writer.write(format(item));
                        writer.newLine();
                    }
                    writer.flush();
                    out.getFD().sync();
                }

            try {
                Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new ArchiveWriteException("Errore di scrittura del file " + path, e);
        } finally {
            try {
                Files.deleteIfExists(tmp);
            } catch (IOException ignored) {
                // pulizia del temporaneo: se non riesce, il prossimo write lo sovrascrive
            }
        }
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
