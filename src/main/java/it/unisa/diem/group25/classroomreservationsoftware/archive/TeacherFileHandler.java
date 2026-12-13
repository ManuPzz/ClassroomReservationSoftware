/**
 * @file TeacherFileHandler.java
 * @brief Gestore del file di testo dei docenti.
 *
 * Definisce il formato di una riga per l'entita' Teacher.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.nio.file.Path;

import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

/**
 * @brief Gestore di file testuali per l'entita' Teacher.
 */
public class TeacherFileHandler extends TextFileHandler<Teacher> {

    /**
     * @brief Costruisce il gestore per il file indicato.
     *
     * @pre path non e' null.
     *
     * @param[in] path percorso del file dei docenti.
     *
     */
    public TeacherFileHandler(Path path) {
        super(path);
    }

    /**
     * @brief Converte una riga di testo in un oggetto Teacher.
     *
     * @param[in] line riga letta dal file.
     *
     * @return l'oggetto Teacher corrispondente.
     *
     * @throws IllegalArgumentException se la riga non rispetta il formato atteso.
     *
     */
    @Override
    protected Teacher parse(String line) {
        String[] item = line.split(";",-1);
        if(item.length != 3){
            throw new IllegalArgumentException("Attese 3 colonne trovate " + item.length); // Se la riga non ha 3 colonne il file è malformato
        }       

        String name = item[0].trim();
        String lastName = item[1].trim();
        String mailAddr = item[2].trim();

        return new Teacher(name, lastName, mailAddr);
    }

    /**
     * @brief Converte un oggetto Teacher nella riga di testo da scrivere.
     *
     * @param[in] item entita' da convertire.
     *
     * @return la riga di testo corrispondente.
     *
     */
    @Override
    protected String format(Teacher item) {
        return String.join(";", item.getName(), item.getLastName(), item.getMailAddr()); //Usa i metodi getter e unisce i dati con formato xx;yy;zz
    }
}
