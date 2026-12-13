package it.unisa.diem.group25.classroomreservationsoftware.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

public class FileArchiveStorageTests {

    @TempDir
    Path tempDir;

    private TeacherFileHandler th;
    private ClassroomFileHandler ch;
    private ReservationFileHandler rh;
    private FileArchiveStorage storage;

    private void setUp() {
        th = new TeacherFileHandler(tempDir.resolve("teachers.txt"));
        ch = new ClassroomFileHandler(tempDir.resolve("classrooms.txt"));
        rh = new ReservationFileHandler(tempDir.resolve("reservations.txt"));
        storage = new FileArchiveStorage(th, ch, rh);
    }

    @Test
    void constructorTest1() {
        setUp();
        assertThrows(NullPointerException.class, () -> new FileArchiveStorage(null, ch, rh));
        assertThrows(NullPointerException.class, () -> new FileArchiveStorage(th, null, rh));
        assertThrows(NullPointerException.class, () -> new FileArchiveStorage(th, ch, null));
    }

    @Test
    void saveLoadTest1() throws ArchiveException {
        setUp();
        Teacher teacher = new Teacher("Ermano", "Lestofanti", "e.lestofanti@studenti.unisa.it");

        storage.save(Teacher.class, Arrays.asList(teacher));
        Collection<Teacher> result = storage.load(Teacher.class);

        assertEquals(1, result.size());
        assertEquals(teacher, result.iterator().next());
        assertFalse(Files.exists(tempDir.resolve("classrooms.txt")));
        assertFalse(Files.exists(tempDir.resolve("reservations.txt")));
    }

    @Test
    void saveLoadTest2() throws ArchiveException {
        setUp();
        Classroom classroom = new Classroom(1, "Classe1", "B1", 1, 250);

        storage.save(Classroom.class, Arrays.asList(classroom));
        Collection<Classroom> result = storage.load(Classroom.class);

        assertEquals(1, result.size());
        assertEquals(classroom, result.iterator().next());
        assertFalse(Files.exists(tempDir.resolve("teachers.txt")));
        assertFalse(Files.exists(tempDir.resolve("reservations.txt")));
    }

    @Test
    void saveLoadTest3() throws ArchiveException {
        setUp();
        Reservation reservation = new Reservation(1, 1, 1, "a@b.it", "Analisi", "Lezione",
                LocalDate.of(2026, 12, 11), LocalTime.of(9, 0), LocalTime.of(11, 0));

        storage.save(Reservation.class, Arrays.asList(reservation));
        Collection<Reservation> result = storage.load(Reservation.class);

        assertEquals(1, result.size());
        assertEquals(reservation, result.iterator().next());
        assertFalse(Files.exists(tempDir.resolve("teachers.txt")));
        assertFalse(Files.exists(tempDir.resolve("classrooms.txt")));
    }

    @Test
    void loadTest1() {
        setUp();
        assertThrows(ArchiveException.class, () -> storage.load(String.class));
    }

    @Test
    void loadTest2() {
        setUp();
        assertThrows(ArchiveReadException.class, () -> storage.load(Teacher.class));
    }

    @Test
    void saveTest1() {
        setUp();
        assertThrows(ArchiveException.class, () -> storage.save(String.class, Arrays.asList("a")));
    }
}