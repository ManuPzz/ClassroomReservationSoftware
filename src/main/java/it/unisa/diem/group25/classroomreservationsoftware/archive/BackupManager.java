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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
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
        this.dataFolder = Objects.requireNonNull(dataFolder,"Il path del folder non può essere null!");
        this.backupFolder = Objects.requireNonNull(backupFolder,"Il path del folder non può essere null!");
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
        if(!verifyIntegrity()) throw new BackupException("Archivio principale non integro"); // Controlla che gli archivi non siano corrotti;
        try {Files.createDirectories(backupFolder);
            Files.copy(dataFolder.resolve("teachers.csv"), backupFolder.resolve("teachers.csv"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(dataFolder.resolve("classrooms.csv"), backupFolder.resolve("classrooms.csv"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(dataFolder.resolve("reservations.csv"), backupFolder.resolve("reservations.csv"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BackupException("Impossibile creare il backup", e);
        }

        if (!new BackupManager(backupFolder, backupFolder).verifyIntegrity()) {
            throw new BackupException("La copia di backup non è integra");
        }
    }

    /**
     * @brief Verifica che i file di dati principali siano leggibili e integri.
     *
     * @return true se l'archivio principale e' integro, false altrimenti.
     *
     */
    public boolean verifyIntegrity() {
        ArchiveStorage storage = new FileArchiveStorage(
            new TeacherFileHandler(dataFolder.resolve("teachers.csv")),
            new ClassroomFileHandler(dataFolder.resolve("classrooms.csv")),
            new ReservationFileHandler(dataFolder.resolve("reservations.csv")));
        try {
            new TeachersArchive(storage);
            new ClassroomsArchive(storage);
            new ReservationsArchive(storage);
            return true;
        } catch (ArchiveException e) {
            return false;
        }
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
        if (!new BackupManager(backupFolder, backupFolder).verifyIntegrity()) {
            throw new BackupException("Backup non disponibile o non integro");
        }
        try {
            Files.createDirectories(dataFolder);
            Files.copy(backupFolder.resolve("teachers.csv"), dataFolder.resolve("teachers.csv"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(backupFolder.resolve("classrooms.csv"), dataFolder.resolve("classrooms.csv"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(backupFolder.resolve("reservations.csv"), dataFolder.resolve("reservations.csv"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BackupException("Impossibile ripristinare il backup", e);
        }
    }
}
