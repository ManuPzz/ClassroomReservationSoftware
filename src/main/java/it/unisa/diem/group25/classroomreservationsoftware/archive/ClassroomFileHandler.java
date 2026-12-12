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
        String[] item = line.split(";",-1);
        if(item.length != 5){
            throw new IllegalArgumentException("Attese 5 colonne trovate " + item.length); // Se la riga non ha 5 colonne il file è malformato
        }     
        
        int id = Integer.parseInt(item[0].trim());
        String name = item[1].trim();
        String building = item[2].trim();
        int floor = Integer.parseInt(item[3].trim());
        int capacity = Integer.parseInt(item[4].trim());

        return new Classroom(id,name,building,floor,capacity);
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
        return String.join(";",
        String.valueOf(item.getId()),
        item.getName(),
        item.getBuilding(),
        String.valueOf(item.getFloor()),
        String.valueOf(item.getCapacity())
        );
    }
}
