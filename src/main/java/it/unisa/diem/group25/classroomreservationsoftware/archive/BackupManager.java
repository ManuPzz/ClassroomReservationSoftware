/**
 * @file BackupManager.java
 * @brief Gestione del backup e del ripristino dell'archivio.
 *
 * Crea una copia di backup dei file di dati alla chiusura dell'applicazione
 * e, all'avvio, verifica l'integrita' dell'archivio principale e lo
 * ripristina dal backup quando necessario (RNF 1.3 e RNF 1.4).
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.nio.file.Path;

/**
 * @brief Gestore delle copie di backup dei file di dati.
 */
public class BackupManager {

    private Path dataFolder;
    private Path backupFolder;

    /**
     * @brief Costruisce il gestore con le cartelle dei dati e del backup.
     *
     * @pre dataFolder e backupFolder non sono null.
     *
     * @param[in] dataFolder cartella dei file di dati principali.
     * @param[in] backupFolder cartella in cui conservare il backup.
     *
     */
    public BackupManager(Path dataFolder, Path backupFolder) {
    }

    /**
     * @brief Crea una copia di backup dei file di dati.
     *
     * @pre La cartella dei dati e' accessibile.
     * @post La cartella di backup contiene una copia aggiornata e verificata dei dati.
     *
     * @throws BackupException se la copia non puo' essere creata o non risulta integra.
     *
     */
    public void createBackup() throws BackupException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Verifica che i file di dati principali siano leggibili e integri.
     *
     * @return true se l'archivio principale e' integro, false altrimenti.
     *
     */
    public boolean verifyIntegrity() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Ripristina l'archivio principale a partire dal backup.
     *
     * @pre Il backup e' disponibile e integro.
     * @post I file di dati principali coincidono con il contenuto del backup.
     *
     * @throws BackupException se il backup non e' disponibile, non e' integro
     *         o il ripristino non riesce.
     *
     */
    public void restore() throws BackupException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
