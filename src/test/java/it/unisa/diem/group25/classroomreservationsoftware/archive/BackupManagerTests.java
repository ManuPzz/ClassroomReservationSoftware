package it.unisa.diem.group25.classroomreservationsoftware.archive;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

public class BackupManagerTests {

    private static final String[] FILES = {"teachers.csv", "classrooms.csv", "reservations.csv"};

    @TempDir
    Path tempDir;

    // Crea nella cartella i tre file di dati, con un solo docente
    private void createData(Path folder, String surname) throws IOException, ArchiveException {
        Files.createDirectories(folder);
        for (String file : FILES) {
            Files.write(folder.resolve(file), new byte[0]);
        }
        new TeacherFileHandler(folder.resolve("teachers.csv"))
                .write(Arrays.asList(new Teacher("Carlo", surname, "c@studenti.unisa.it")));
    }

    private void corrupt(Path file) throws IOException {
        Files.write(file, "riga non valida".getBytes(StandardCharsets.UTF_8));
    }

    private void assertSameFiles(Path expected, Path actual) throws IOException {
        for (String file : FILES) {
            assertArrayEquals(Files.readAllBytes(expected.resolve(file)),
                    Files.readAllBytes(actual.resolve(file)));
        }
    }

    @Test
    void constructorTest1() {
        assertThrows(NullPointerException.class, () -> new BackupManager(null, tempDir));
        assertThrows(NullPointerException.class, () -> new BackupManager(tempDir, null));
    }

    @Test
    void verifyIntegrityTest1() throws IOException, ArchiveException {
        Path data = tempDir.resolve("data");
        createData(data, "Rossi");

        assertTrue(new BackupManager(data, tempDir.resolve("backup")).verifyIntegrity());
    }

    @Test
    void verifyIntegrityTest2() {
        // I file non esistono
        assertFalse(new BackupManager(tempDir.resolve("data"), tempDir.resolve("backup")).verifyIntegrity());
    }

    @Test
    void verifyIntegrityTest3() throws IOException, ArchiveException {
        Path data = tempDir.resolve("data");
        createData(data, "Rossi");
        corrupt(data.resolve("teachers.csv"));

        assertFalse(new BackupManager(data, tempDir.resolve("backup")).verifyIntegrity());
    }

    @Test
    void createBackupTest1() throws IOException, ArchiveException {
        Path data = tempDir.resolve("data");
        Path backup = tempDir.resolve("backup");
        createData(data, "Rossi");

        new BackupManager(data, backup).createBackup();

        assertSameFiles(data, backup);
    }

    @Test
    void createBackupTest2() throws IOException, ArchiveException {
        // Il backup vecchio viene aggiornato
        Path data = tempDir.resolve("data");
        Path backup = tempDir.resolve("backup");
        createData(data, "Rossi");
        createData(backup, "Verdi");

        new BackupManager(data, backup).createBackup();

        assertSameFiles(data, backup);
    }

    @Test
    void createBackupTest3() throws IOException, ArchiveException {
        // Dati corrotti: il backup esistente non deve cambiare
        Path data = tempDir.resolve("data");
        Path backup = tempDir.resolve("backup");
        createData(data, "Rossi");
        createData(backup, "Verdi");
        corrupt(data.resolve("teachers.csv"));
        byte[] before = Files.readAllBytes(backup.resolve("teachers.csv"));

        assertThrows(BackupException.class, () -> new BackupManager(data, backup).createBackup());

        assertArrayEquals(before, Files.readAllBytes(backup.resolve("teachers.csv")));
    }

    @Test
    void createBackupTest4() throws IOException, ArchiveException {
        // Al posto della cartella di backup c'e' un file
        Path data = tempDir.resolve("data");
        Path backup = tempDir.resolve("backup");
        createData(data, "Rossi");
        Files.write(backup, new byte[0]);

        assertThrows(BackupException.class, () -> new BackupManager(data, backup).createBackup());
    }

    @Test
    void restoreTest1() throws IOException, ArchiveException, BackupException {
        Path data = tempDir.resolve("data");
        Path backup = tempDir.resolve("backup");
        createData(data, "Rossi");
        createData(backup, "Verdi");
        corrupt(data.resolve("teachers.csv"));

        new BackupManager(data, backup).restore();

        assertSameFiles(backup, data);
    }

    @Test
    void restoreTest2() throws IOException, ArchiveException, BackupException {
        // La cartella dei dati non esiste piu'
        Path data = tempDir.resolve("data");
        Path backup = tempDir.resolve("backup");
        createData(backup, "Verdi");

        new BackupManager(data, backup).restore();

        assertSameFiles(backup, data);
    }

    @Test
    void restoreTest3() throws IOException, ArchiveException {
        // Backup assente: i dati non devono cambiare
        Path data = tempDir.resolve("data");
        createData(data, "Rossi");
        byte[] before = Files.readAllBytes(data.resolve("teachers.csv"));

        assertThrows(BackupException.class,
                () -> new BackupManager(data, tempDir.resolve("backup")).restore());

        assertArrayEquals(before, Files.readAllBytes(data.resolve("teachers.csv")));
    }

    @Test
    void restoreTest4() throws IOException, ArchiveException {
        // Backup corrotto: i dati non devono cambiare
        Path data = tempDir.resolve("data");
        Path backup = tempDir.resolve("backup");
        createData(data, "Rossi");
        createData(backup, "Verdi");
        corrupt(backup.resolve("teachers.csv"));
        byte[] before = Files.readAllBytes(data.resolve("teachers.csv"));

        assertThrows(BackupException.class, () -> new BackupManager(data, backup).restore());

        assertArrayEquals(before, Files.readAllBytes(data.resolve("teachers.csv")));
    }
}