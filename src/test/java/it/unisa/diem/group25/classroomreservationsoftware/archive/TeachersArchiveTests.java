package it.unisa.diem.group25.classroomreservationsoftware.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

public class TeachersArchiveTests {

    @TempDir
    Path tempDir;

    private final Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "e.lestofanti@studenti.unisa.it");
    private final Teacher teacher2 = new Teacher("Carlo", "Manigoldi", "c.manigoldi@studenti.unisa.it");

    private FileArchiveStorage newStorage() {
        return new FileArchiveStorage(
                new TeacherFileHandler(tempDir.resolve("teachers.txt")),
                new ClassroomFileHandler(tempDir.resolve("classrooms.txt")),
                new ReservationFileHandler(tempDir.resolve("reservations.txt")));
    }

    @Test
    void constructorTest1() {
        assertThrows(NullPointerException.class, () -> new TeachersArchive(null));
    }

    @Test
    void constructorTest2() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Teacher.class, Arrays.asList(teacher1, teacher2));

        TeachersArchive archive = new TeachersArchive(storage);

        assertEquals(2, archive.getData().size());
        assertEquals(teacher1, archive.getData().get(teacher1.getMailAddr()));
        assertEquals(teacher2, archive.getData().get(teacher2.getMailAddr()));
    }

    @Test
    void constructorTest3() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Teacher.class, new ArrayList<Teacher>());

        TeachersArchive archive = new TeachersArchive(storage);

        assertTrue(archive.getData().isEmpty());
    }

    @Test
    void constructorTest4() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        Teacher duplicate = new Teacher("Carlo", "Manigoldi", teacher1.getMailAddr());
        storage.save(Teacher.class, Arrays.asList(teacher1, duplicate));

        assertThrows(CorruptedArchiveException.class, () -> new TeachersArchive(storage));
    }

    @Test
    void constructorTest5() {
        // Il file non esiste
        assertThrows(ArchiveReadException.class, () -> new TeachersArchive(newStorage()));
    }

    @Test
    void saveTest1() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Teacher.class, Arrays.asList(teacher1));
        TeachersArchive archive = new TeachersArchive(storage);

        archive.getData().put(teacher2.getMailAddr(), teacher2);
        archive.getData().remove(teacher1.getMailAddr());
        archive.save();

        TeachersArchive reloaded = new TeachersArchive(storage);
        assertEquals(1, reloaded.getData().size());
        assertTrue(reloaded.getData().containsKey(teacher2.getMailAddr()));
    }

    @Test
    void saveTest2() throws ArchiveException, IOException {
        FileArchiveStorage storage = newStorage();
        storage.save(Teacher.class, Arrays.asList(teacher1));
        TeachersArchive archive = new TeachersArchive(storage);

        // Sostituisco il file con una cartella, cosi' la scrittura fallisce
        Files.delete(tempDir.resolve("teachers.txt"));
        Files.createDirectory(tempDir.resolve("teachers.txt"));

        assertThrows(ArchiveWriteException.class, () -> archive.save());
    }
}