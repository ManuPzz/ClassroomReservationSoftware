/**
 * @file BuildingConfigReader.java
 * @brief Lettore della configurazione degli edifici e dei piani.
 *
 * Legge da file di testo l'elenco costante degli edifici con i relativi
 * piani, utilizzato per popolare i menu del modulo di inserimento aula.
 * La configurazione non e' modificabile dall'applicazione (BF 2.1).
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * @brief Lettore della configurazione costante degli edifici.
 */
public class BuildingConfigReader {

    private Path configPath;

    /**
     * @brief Costruisce il lettore per il file di configurazione indicato.
     *
     * @pre configPath non e' null.
     *
     * @param[in] configPath percorso del file di configurazione.
     *
     */
    public BuildingConfigReader(Path configPath) {
    }

    /**
     * @brief Carica la configurazione degli edifici.
     *
     * @return mappa che associa a ogni edificio l'elenco dei suoi piani.
     *
     * @throws ArchiveReadException se il file non e' leggibile o non e' valido.
     *
     */
    public Map<String, List<Integer>> loadBuildingConfig() throws ArchiveReadException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
