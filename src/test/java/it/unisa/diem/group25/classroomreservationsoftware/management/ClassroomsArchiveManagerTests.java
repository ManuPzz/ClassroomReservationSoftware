package it.unisa.diem.group25.classroomreservationsoftware.management;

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
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveWriteException;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ClassroomFileHandler;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ClassroomsArchive;
import it.unisa.diem.group25.classroomreservationsoftware.archive.FileArchiveStorage;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ReservationFileHandler;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ReservationsArchive;
import it.unisa.diem.group25.classroomreservationsoftware.archive.TeacherFileHandler;
import it.unisa.diem.group25.classroomreservationsoftware.archive.TeachersArchive;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

public class ClassroomsArchiveManagerTests {

    @TempDir
    Path tempDir;

    // Ordinate per nome: Aula Magna, Aula Studio, Laboratorio
    private final Classroom magna = new Classroom(1, "Aula Magna", "B1", 0, 200);
    private final Classroom lab = new Classroom(2, "Laboratorio", "B2", 1, 50);
    private final Classroom studio = new Classroom(13, "Aula Studio", "B1", 2, 30);
    private final Teacher teacher = new Teacher("Mario", "Rossi", "m.rossi@studenti.unisa.it");

    private FileArchiveStorage storage;
    private TeachersArchive teachersArchive;
    private ClassroomsArchive classroomsArchive;
    private ReservationsArchive reservationsArchive;
    private ReservationsArchiveManager resManager;
    private ClassroomsArchiveManager manager;

    @BeforeEach
    void setUp() throws ArchiveException {
        storage = new FileArchiveStorage(
                new TeacherFileHandler(tempDir.resolve("teachers.txt")),
                new ClassroomFileHandler(tempDir.resolve("classrooms.txt")),
                new ReservationFileHandler(tempDir.resolve("reservations.txt")));
        // Creo i tre file vuoti, altrimenti gli archivi non si possono caricare
        storage.save(Teacher.class, new ArrayList<Teacher>());
        storage.save(Classroom.class, new ArrayList<Classroom>());
        storage.save(Reservation.class, new ArrayList<Reservation>());

        teachersArchive = new TeachersArchive(storage);
        classroomsArchive = new ClassroomsArchive(storage);
        reservationsArchive = new ReservationsArchive(storage);
        resManager = new ReservationsArchiveManager(reservationsArchive, classroomsArchive, teachersArchive);
        manager = new ClassroomsArchiveManager(classroomsArchive, resManager);

        teachersArchive.getData().put(teacher.getMailAddr(), teacher);
    }

    // Sostituisce il file con una cartella, cosi' la scrittura fallisce
    private void breakFile(String name) throws IOException {
        Files.delete(tempDir.resolve(name));
        Files.createDirectory(tempDir.resolve(name));
    }

    private Reservation reservationIn(Classroom room, LocalDate date, int start, int end) {
        return new Reservation(0, 1, room.getId(), teacher.getMailAddr(), "Analisi", "Lezione",
                date, LocalTime.of(start, 0), LocalTime.of(end, 0));
    }

    private void addAll() throws Exception {
        manager.addClassroom(lab);
        manager.addClassroom(studio);
        manager.addClassroom(magna);
    }

    @Test
    void getClassroomsTest1() {
        assertTrue(manager.getClassrooms().isEmpty());
    }

    @Test
    void getClassroomsTest2() throws Exception {
        // Ordine per nome, indipendente da quello di inserimento
        addAll();

        assertEquals(Arrays.asList(magna, studio, lab), manager.getClassrooms());
    }

    @Test
    void getClassroomsTest3() throws Exception {
        // La lista restituita e' una copia: modificarla non tocca l'archivio
        manager.addClassroom(magna);

        manager.getClassrooms().clear();

        assertEquals(1, manager.getClassrooms().size());
    }

    @Test
    void findClassroomsTest1() throws Exception {
        addAll();

        // Contiene, senza distinzione tra maiuscole e minuscole
        assertEquals(Arrays.asList(magna, studio), manager.findClassrooms("Name", "AULA"));
    }

    @Test
    void findClassroomsTest2() throws Exception {
        addAll();

        // Il codice contiene le cifre indicate: 1 e 13
        assertEquals(Arrays.asList(magna, studio), manager.findClassrooms("Id", "1"));
    }

    @Test
    void findClassroomsTest3() throws Exception {
        addAll();

        assertEquals(Arrays.asList(studio), manager.findClassrooms("Id", "13"));
    }

    @Test
    void findClassroomsTest4() throws Exception {
        addAll();

        // Capienza minima: almeno 50 posti (50 compreso)
        assertEquals(Arrays.asList(magna, lab), manager.findClassrooms("Capacity", "50"));
    }

    @Test
    void findClassroomsTest5() throws Exception {
        addAll();

        assertTrue(manager.findClassrooms("Capacity", "1000").isEmpty());
    }

    @Test
    void findClassroomsTest6() throws Exception {
        addAll();

        assertThrows(InvalidDataException.class, () -> manager.findClassrooms("Capacity", "abc"));
    }

    @Test
    void findClassroomsTest7() throws Exception {
        addAll();

        // Valore vuoto: tutte le aule, anche con "Capacity"
        assertEquals(Arrays.asList(magna, studio, lab), manager.findClassrooms("Capacity", ""));
        assertEquals(Arrays.asList(magna, studio, lab), manager.findClassrooms("Name", ""));
    }

    @Test
    void findClassroomsTest8() throws Exception {
        addAll();

        // Criterio sconosciuto: lista vuota
        assertTrue(manager.findClassrooms("Sconosciuto", "1").isEmpty());
    }

    @Test
    void findClassroomsTest9() throws Exception {
        // Lettere nel campo Id: nessun errore, nessun risultato
        addAll();

        assertTrue(manager.findClassrooms("Id", "abc").isEmpty());
    }

    @Test
    void addClassroomTest1() throws Exception {
        manager.addClassroom(magna);

        assertEquals(Arrays.asList(magna), manager.getClassrooms());
        // L'aula e' stata scritta su file
        assertEquals(1, new ClassroomsArchive(storage).getData().size());
    }

    @Test
    void addClassroomTest2() throws Exception {
        manager.addClassroom(magna);
        Classroom sameId = new Classroom(magna.getId(), "Altra", "B2", 1, 10);

        assertThrows(DuplicateKeyException.class, () -> manager.addClassroom(sameId));

        // L'aula originale non e' stata toccata
        assertEquals("Aula Magna", manager.getClassrooms().get(0).getName());
        assertEquals(1, manager.getClassrooms().size());
    }

    @Test
    void addClassroomTest3() {
        Classroom zero = new Classroom(5, "Zero", "B1", 0, 0);

        assertThrows(InvalidDataException.class, () -> manager.addClassroom(zero));
        assertTrue(manager.getClassrooms().isEmpty());
    }

    @Test
    void addClassroomTest4() {
        Classroom negative = new Classroom(5, "Negativa", "B1", 0, -10);

        assertThrows(InvalidDataException.class, () -> manager.addClassroom(negative));
        assertTrue(manager.getClassrooms().isEmpty());
    }

    @Test
    void addClassroomTest5() throws Exception {
        // Il piano puo' essere negativo (seminterrato)
        Classroom basement = new Classroom(7, "Seminterrato", "B1", -1, 20);

        manager.addClassroom(basement);

        assertEquals(Arrays.asList(basement), manager.getClassrooms());
    }

    @Test
    void addClassroomTest6() throws Exception {
        breakFile("classrooms.txt");

        assertThrows(ArchiveWriteException.class, () -> manager.addClassroom(magna));

        // Rollback: l'aula non deve essere rimasta in memoria
        assertTrue(manager.getClassrooms().isEmpty());
    }

    @Test
    void updateClassroomTest1() throws Exception {
        manager.addClassroom(magna);
        Classroom updated = new Classroom(magna.getId(), "Aula Grande", "B2", 1, 300);

        manager.updateClassroom(updated);

        Classroom result = manager.getClassrooms().get(0);
        assertEquals("Aula Grande", result.getName());
        assertEquals("B2", result.getBuilding());
        assertEquals(300, result.getCapacity());
        assertEquals(1, manager.getClassrooms().size());
        assertEquals("Aula Grande", new ClassroomsArchive(storage).getData().get(magna.getId()).getName());
    }

    @Test
    void updateClassroomTest2() {
        assertThrows(EntityNotFoundException.class, () -> manager.updateClassroom(magna));

        // Non deve essere stata creata un'aula nuova
        assertTrue(manager.getClassrooms().isEmpty());
    }

    @Test
    void updateClassroomTest3() throws Exception {
        manager.addClassroom(magna);
        Classroom invalid = new Classroom(magna.getId(), "Aula Grande", "B2", 1, 0);

        assertThrows(InvalidDataException.class, () -> manager.updateClassroom(invalid));

        // I dati non sono cambiati
        assertEquals("Aula Magna", manager.getClassrooms().get(0).getName());
    }

    @Test
    void updateClassroomTest4() throws Exception {
        manager.addClassroom(magna);
        breakFile("classrooms.txt");
        Classroom updated = new Classroom(magna.getId(), "Aula Grande", "B2", 1, 300);

        assertThrows(ArchiveWriteException.class, () -> manager.updateClassroom(updated));

        // Rollback: restano i dati precedenti
        assertEquals("Aula Magna", manager.getClassrooms().get(0).getName());
    }

    @Test
    void deleteClassroomTest1() throws Exception {
        addAll();

        manager.deleteClassroom(lab.getId());

        assertEquals(Arrays.asList(magna, studio), manager.getClassrooms());
        assertEquals(2, new ClassroomsArchive(storage).getData().size());
    }

    @Test
    void deleteClassroomTest2() {
        assertThrows(EntityNotFoundException.class, () -> manager.deleteClassroom(999));
    }

    @Test
    void deleteClassroomTest3() throws Exception {
        // Elimina a cascata solo le prenotazioni dell'aula cancellata
        manager.addClassroom(magna);
        manager.addClassroom(lab);
        resManager.addReservation(reservationIn(magna, LocalDate.of(2027, 1, 11), 9, 11));
        resManager.addReservation(reservationIn(lab, LocalDate.of(2027, 1, 12), 9, 11));

        manager.deleteClassroom(magna.getId());

        List<Reservation> left = resManager.getReservations();
        assertEquals(1, left.size());
        assertEquals(lab.getId(), left.get(0).getClassroomID());
    }

    @Test
    void deleteClassroomTest4() throws Exception {
        manager.addClassroom(magna);
        breakFile("classrooms.txt");

        assertThrows(ArchiveWriteException.class, () -> manager.deleteClassroom(magna.getId()));

        // Rollback: l'aula e' stata reinserita
        assertEquals(Arrays.asList(magna), manager.getClassrooms());
    }

    @Test
    void countReservationsOfTest1() throws Exception {
        manager.addClassroom(magna);

        assertEquals(0, manager.countReservationsOf(magna));
    }

    @Test
    void countReservationsOfTest2() throws Exception {
        // Le occorrenze di una serie si contano una per una (4 lunedi' dal 4 al 25 gennaio 2027)
        manager.addClassroom(magna);
        manager.addClassroom(lab);
        resManager.addReservation(new Reservation(0, 1, magna.getId(), teacher.getMailAddr(),
                "Analisi", "Lezione", LocalDate.of(2027, 1, 4), LocalTime.of(9, 0), LocalTime.of(11, 0),
                true, LocalDate.of(2027, 1, 25)));
        resManager.addReservation(new Reservation(0, 2, lab.getId(), teacher.getMailAddr(),
                "Fisica", "Lezione", LocalDate.of(2027, 1, 5), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        assertEquals(4, manager.countReservationsOf(magna));
        assertEquals(1, manager.countReservationsOf(lab));
    }

    @Test
    void countReservationsOfTest3() throws Exception {
        // null non deve contare tutte le prenotazioni
        manager.addClassroom(magna);
        resManager.addReservation(reservationIn(magna, LocalDate.of(2027, 1, 11), 9, 11));

        assertEquals(0, manager.countReservationsOf(null));
    }
}
