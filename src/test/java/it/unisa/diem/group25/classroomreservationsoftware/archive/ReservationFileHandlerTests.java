package it.unisa.diem.group25.classroomreservationsoftware.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;

public class ReservationFileHandlerTests {

    @TempDir
    Path tempDir;

    @Test
    void formatParseTest1() {
        ReservationFileHandler handler = new ReservationFileHandler(tempDir.resolve("reservations.txt"));
        Reservation reservation = new Reservation(1, 2, 3, "e.lestofanti@studenti.unisa.it",
                "Analisi", "Lezione", LocalDate.of(2026, 12, 11),
                LocalTime.of(9, 30), LocalTime.of(11, 0));

        Reservation result = handler.parse(handler.format(reservation));

        assertEquals(reservation.getId(), result.getId());
        assertEquals(reservation.getGroupId(), result.getGroupId());
        assertEquals(reservation.getClassroomID(), result.getClassroomID());
        assertEquals(reservation.getTeacherMailAddr(), result.getTeacherMailAddr());
        assertEquals(reservation.getActivityName(), result.getActivityName());
        assertEquals(reservation.getActivityType(), result.getActivityType());
        assertEquals(reservation.getReservationDate(), result.getReservationDate());
        assertEquals(reservation.getStartTime(), result.getStartTime());
        assertEquals(reservation.getEndTime(), result.getEndTime());
        assertFalse(result.isWeekRecurrence());
        assertNull(result.getWeekRecurrenceEndDate());
    }

    @Test
    void formatParseTest2() {
        ReservationFileHandler handler = new ReservationFileHandler(tempDir.resolve("reservations.txt"));
        Reservation reservation = new Reservation(2, 2, 4, "c.manigoldi@studenti.unisa.it",
                "Fisica", "Esame", LocalDate.of(2026, 12, 14),
                LocalTime.of(14, 0), LocalTime.of(16, 30),
                true, LocalDate.of(2027, 2, 1));

        Reservation result = handler.parse(handler.format(reservation));

        assertEquals(reservation.getId(), result.getId());
        assertEquals(reservation.getReservationDate(), result.getReservationDate());
        assertEquals(reservation.getStartTime(), result.getStartTime());
        assertEquals(reservation.getEndTime(), result.getEndTime());
        assertTrue(result.isWeekRecurrence());
        assertEquals(reservation.getWeekRecurrenceEndDate(), result.getWeekRecurrenceEndDate());
    }

    @Test
    void parseTest1() {
        ReservationFileHandler handler = new ReservationFileHandler(tempDir.resolve("reservations.txt"));

        assertThrows(IllegalArgumentException.class, () -> handler.parse("1;2;3"));
    }

    @Test
    void parseTest2() {
        ReservationFileHandler handler = new ReservationFileHandler(tempDir.resolve("reservations.txt"));

        assertThrows(IllegalArgumentException.class,
                () -> handler.parse("1;2;3;a@b.it;Analisi;Lezione;11/12/2026;09:30;11:00;false;"));
    }

    @Test
    void parseTest3() {
        ReservationFileHandler handler = new ReservationFileHandler(tempDir.resolve("reservations.txt"));

        assertThrows(IllegalArgumentException.class,
                () -> handler.parse("x;2;3;a@b.it;Analisi;Lezione;2026-12-11;09:30;11:00;false;"));
    }

    @Test
    void writeReadTest1() throws ArchiveException {
        ReservationFileHandler handler = new ReservationFileHandler(tempDir.resolve("reservations.txt"));
        Reservation reservation1 = new Reservation(1, 1, 1, "a@b.it", "Analisi", "Lezione",
                LocalDate.of(2026, 12, 11), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Reservation reservation2 = new Reservation(2, 1, 2, "c@d.it", "Fisica", "Esame",
                LocalDate.of(2026, 12, 14), LocalTime.of(14, 0), LocalTime.of(16, 0),
                true, LocalDate.of(2027, 2, 1));

        handler.write(Arrays.asList(reservation1, reservation2));
        Collection<Reservation> result = handler.read();

        assertEquals(2, result.size());
    }

    @Test
    void readTest1() throws IOException {
        Path file = tempDir.resolve("reservations.txt");
        Files.write(file, Arrays.asList(
                "1;2;3;a@b.it;Analisi;Lezione;2026-12-11;09:30;11:00;false;",
                "riga;rotta"));
        ReservationFileHandler handler = new ReservationFileHandler(file);

        assertThrows(CorruptedArchiveException.class, () -> handler.read());
    }

    @Test
    void readTest2() {
        ReservationFileHandler handler = new ReservationFileHandler(tempDir.resolve("manca.txt"));

        assertThrows(ArchiveReadException.class, () -> handler.read());
    }

    @Test
    void constructorTest1() {
        assertThrows(NullPointerException.class, () -> new ReservationFileHandler(null));
    }
}