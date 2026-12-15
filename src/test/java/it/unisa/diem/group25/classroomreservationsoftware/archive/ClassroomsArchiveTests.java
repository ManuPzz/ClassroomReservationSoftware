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

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;

public class ClassroomsArchiveTests {

    @TempDir
    Path tempDir;

    private final Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
    private final Classroom classroom2 = new Classroom(2, "Classe2", "B2", 3, 100);

    private FileArchiveStorage newStorage() {
        return new FileArchiveStorage(
                new TeacherFileHandler(tempDir.resolve("teachers.txt")),
                new ClassroomFileHandler(tempDir.resolve("classrooms.txt")),
                new ReservationFileHandler(tempDir.resolve("reservations.txt")));
    }

    @Test
    void constructorTest1() {
        assertThrows(NullPointerException.class, () -> new ClassroomsArchive(null));
    }

    @Test
    void constructorTest2() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Classroom.class, Arrays.asList(classroom1, classroom2));

        ClassroomsArchive archive = new ClassroomsArchive(storage);

        assertEquals(2, archive.getData().size());
        assertEquals(classroom1, archive.getData().get(classroom1.getId()));
        assertEquals(classroom2, archive.getData().get(classroom2.getId()));
    }

    @Test
    void constructorTest3() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Classroom.class, new ArrayList<Classroom>());

        ClassroomsArchive archive = new ClassroomsArchive(storage);

        assertTrue(archive.getData().isEmpty());
    }

    @Test
    void constructorTest4() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        Classroom duplicate = new Classroom(classroom1.getId(), "Classe2", "B2", 3, 100);
        storage.save(Classroom.class, Arrays.asList(classroom1, duplicate));

        assertThrows(CorruptedArchiveException.class, () -> new ClassroomsArchive(storage));
    }

    @Test
    void constructorTest5() {
        // Il file non esiste
        assertThrows(ArchiveReadException.class, () -> new ClassroomsArchive(newStorage()));
    }

    @Test
    void saveTest1() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Classroom.class, Arrays.asList(classroom1));
        ClassroomsArchive archive = new ClassroomsArchive(storage);

        archive.getData().put(classroom2.getId(), classroom2);
        archive.getData().remove(classroom1.getId());
        archive.save();

        ClassroomsArchive reloaded = new ClassroomsArchive(storage);
        assertEquals(1, reloaded.getData().size());
        assertTrue(reloaded.getData().containsKey(classroom2.getId()));
    }

    @Test
    void saveTest2() throws ArchiveException, IOException {
        FileArchiveStorage storage = newStorage();
        storage.save(Classroom.class, Arrays.asList(classroom1));
        ClassroomsArchive archive = new ClassroomsArchive(storage);

        // Sostituisco il file con una cartella, cosi' la scrittura fallisce
        Files.delete(tempDir.resolve("classrooms.txt"));
        Files.createDirectory(tempDir.resolve("classrooms.txt"));

        assertThrows(ArchiveWriteException.class, () -> archive.save());
    }
}