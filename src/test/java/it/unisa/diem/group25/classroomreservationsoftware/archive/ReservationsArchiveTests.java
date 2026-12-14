package it.unisa.diem.group25.classroomreservationsoftware.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;

public class ReservationsArchiveTests {

    @TempDir
    Path tempDir;

    private final Reservation reservation1 = new Reservation(1, 1, 1, "a@b.it", "Analisi", "Lezione",
            LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), LocalTime.of(11, 0));
    private final Reservation reservation2 = new Reservation(2, 2, 2, "c@d.it", "Fisica", "Esame",
            LocalDate.of(2026, 12, 11), LocalTime.of(14, 0), LocalTime.of(16, 0));

    private FileArchiveStorage newStorage() {
        return new FileArchiveStorage(
                new TeacherFileHandler(tempDir.resolve("teachers.txt")),
                new ClassroomFileHandler(tempDir.resolve("classrooms.txt")),
                new ReservationFileHandler(tempDir.resolve("reservations.txt")));
    }

    @Test
    void constructorTest1() {
        assertThrows(NullPointerException.class, () -> new ReservationsArchive(null));
    }

    @Test
    void constructorTest2() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Reservation.class, Arrays.asList(reservation1, reservation2));

        ReservationsArchive archive = new ReservationsArchive(storage);

        // L'insieme e' ordinato per data, non per ordine di caricamento
        assertEquals(Arrays.asList(reservation2, reservation1), new ArrayList<>(archive.getData()));
    }

    @Test
    void constructorTest3() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Reservation.class, new ArrayList<Reservation>());

        ReservationsArchive archive = new ReservationsArchive(storage);

        assertTrue(archive.getData().isEmpty());
    }

    @Test
    void constructorTest4() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Reservation.class, Arrays.asList(reservation1, reservation1));

        assertThrows(CorruptedArchiveException.class, () -> new ReservationsArchive(storage));
    }

    @Test
    void constructorTest5() {
        // Il file non esiste
        assertThrows(ArchiveReadException.class, () -> new ReservationsArchive(newStorage()));
    }

    @Test
    void saveTest1() throws ArchiveException {
        FileArchiveStorage storage = newStorage();
        storage.save(Reservation.class, Arrays.asList(reservation1));
        ReservationsArchive archive = new ReservationsArchive(storage);

        archive.getData().add(reservation2);
        archive.save();

        ReservationsArchive reloaded = new ReservationsArchive(storage);
        assertEquals(Arrays.asList(reservation2, reservation1), new ArrayList<>(reloaded.getData()));
    }

    @Test
    void saveTest2() throws ArchiveException, IOException {
        FileArchiveStorage storage = newStorage();
        storage.save(Reservation.class, Arrays.asList(reservation1));
        ReservationsArchive archive = new ReservationsArchive(storage);

        // Sostituisco il file con una cartella, cosi' la scrittura fallisce
        Files.delete(tempDir.resolve("reservations.txt"));
        Files.createDirectory(tempDir.resolve("reservations.txt"));

        assertThrows(ArchiveWriteException.class, () -> archive.save());
    }
}