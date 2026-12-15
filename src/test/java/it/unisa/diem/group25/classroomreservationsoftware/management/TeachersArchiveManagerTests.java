package it.unisa.diem.group25.classroomreservationsoftware.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

public class TeachersArchiveManagerTests {

    @TempDir
    Path tempDir;

    private final Teacher rossi = new Teacher("Mario", "Rossi", "m.rossi@studenti.unisa.it");
    private final Teacher verdi = new Teacher("Anna", "Verdi", "a.verdi@studenti.unisa.it");
    private final Teacher bianchi = new Teacher("Luca", "Bianchi", "l.bianchi@studenti.unisa.it");
    private final Classroom classroom = new Classroom(1, "Aula Magna", "B1", 0, 200);

    private FileArchiveStorage storage;
    private TeachersArchive teachersArchive;
    private ClassroomsArchive classroomsArchive;
    private ReservationsArchive reservationsArchive;
    private ReservationsArchiveManager resManager;
    private TeachersArchiveManager manager;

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
        manager = new TeachersArchiveManager(teachersArchive, resManager);

        classroomsArchive.getData().put(classroom.getId(), classroom);
    }

    // Sostituisce il file con una cartella, cosi' la scrittura fallisce
    private void breakFile(String name) throws IOException {
        Files.delete(tempDir.resolve(name));
        Files.createDirectory(tempDir.resolve(name));
    }

    private Reservation reservationOf(Teacher teacher, LocalDate date, int start, int end) {
        return new Reservation(0, 1, classroom.getId(), teacher.getMailAddr(), "Analisi", "Lezione",
                date, LocalTime.of(start, 0), LocalTime.of(end, 0));
    }

    @Test
    void getTeachersTest1() {
        assertTrue(manager.getTeachers().isEmpty());
    }

    @Test
    void getTeachersTest2() throws Exception {
        // Ordine per cognome, indipendente da quello di inserimento
        manager.addTeacher(verdi);
        manager.addTeacher(rossi);
        manager.addTeacher(bianchi);

        assertEquals(Arrays.asList(bianchi, rossi, verdi), manager.getTeachers());
    }

    @Test
    void getTeachersTest3() throws Exception {
        // La lista restituita e' una copia: modificarla non tocca l'archivio
        manager.addTeacher(rossi);

        manager.getTeachers().clear();

        assertEquals(1, manager.getTeachers().size());
    }

    @Test
    void findTeachersTest1() throws Exception {
        manager.addTeacher(rossi);
        manager.addTeacher(verdi);

        // Contiene, senza distinzione tra maiuscole e minuscole
        assertEquals(Arrays.asList(rossi), manager.findTeachers("LastName", "OSS"));
    }

    @Test
    void findTeachersTest2() throws Exception {
        manager.addTeacher(rossi);
        manager.addTeacher(verdi);

        assertEquals(Arrays.asList(verdi), manager.findTeachers("Email", "A.VERDI"));
    }

    @Test
    void findTeachersTest3() throws Exception {
        manager.addTeacher(verdi);
        manager.addTeacher(rossi);

        // Valore vuoto: tutti i docenti, ordinati
        assertEquals(Arrays.asList(rossi, verdi), manager.findTeachers("LastName", ""));
    }

    @Test
    void findTeachersTest4() throws Exception {
        manager.addTeacher(rossi);

        assertTrue(manager.findTeachers("LastName", "zzz").isEmpty());
    }

    @Test
    void findTeachersTest5() throws Exception {
        manager.addTeacher(rossi);

        // Criterio sconosciuto: lista vuota
        assertTrue(manager.findTeachers("Sconosciuto", "rossi").isEmpty());
    }

    @Test
    void findTeachersTest6() throws Exception {
        // Il cognome non deve essere cercato nell'e-mail e viceversa
        manager.addTeacher(rossi);

        assertTrue(manager.findTeachers("LastName", "studenti").isEmpty());
        assertTrue(manager.findTeachers("Email", "Mario").isEmpty());
    }

    @Test
    void addTeacherTest1() throws Exception {
        manager.addTeacher(rossi);

        assertEquals(Arrays.asList(rossi), manager.getTeachers());
        // Il docente e' stato scritto su file
        assertEquals(1, new TeachersArchive(storage).getData().size());
    }

    @Test
    void addTeacherTest2() throws Exception {
        manager.addTeacher(rossi);
        Teacher sameMail = new Teacher("Altro", "Nome", rossi.getMailAddr());

        assertThrows(DuplicateKeyException.class, () -> manager.addTeacher(sameMail));

        // Il docente originale non e' stato toccato
        assertEquals("Rossi", manager.getTeachers().get(0).getLastName());
        assertEquals(1, manager.getTeachers().size());
    }

    @Test
    void addTeacherTest3() throws Exception {
        breakFile("teachers.txt");

        assertThrows(ArchiveWriteException.class, () -> manager.addTeacher(rossi));

        // Rollback: il docente non deve essere rimasto in memoria
        assertTrue(manager.getTeachers().isEmpty());
    }

    @Test
    void updateTeacherTest1() throws Exception {
        manager.addTeacher(rossi);
        Teacher updated = new Teacher("Marco", "Russo", rossi.getMailAddr());

        manager.updateTeacher(updated);

        Teacher result = manager.getTeachers().get(0);
        assertEquals("Marco", result.getName());
        assertEquals("Russo", result.getLastName());
        assertEquals(1, manager.getTeachers().size());
        assertEquals("Russo", new TeachersArchive(storage).getData().get(rossi.getMailAddr()).getLastName());
    }

    @Test
    void updateTeacherTest2() {
        assertThrows(EntityNotFoundException.class, () -> manager.updateTeacher(rossi));

        // Non deve essere stato creato un docente nuovo
        assertTrue(manager.getTeachers().isEmpty());
    }

    @Test
    void updateTeacherTest3() throws Exception {
        manager.addTeacher(rossi);
        breakFile("teachers.txt");
        Teacher updated = new Teacher("Marco", "Russo", rossi.getMailAddr());

        assertThrows(ArchiveWriteException.class, () -> manager.updateTeacher(updated));

        // Rollback: restano i dati precedenti
        assertEquals("Rossi", manager.getTeachers().get(0).getLastName());
    }

    @Test
    void deleteTeacherTest1() throws Exception {
        manager.addTeacher(rossi);
        manager.addTeacher(verdi);

        manager.deleteTeacher(rossi.getMailAddr());

        assertEquals(Arrays.asList(verdi), manager.getTeachers());
        assertEquals(1, new TeachersArchive(storage).getData().size());
    }

    @Test
    void deleteTeacherTest2() {
        assertThrows(EntityNotFoundException.class, () -> manager.deleteTeacher("non@esiste.it"));
    }

    @Test
    void deleteTeacherTest3() throws Exception {
        // Elimina a cascata solo le prenotazioni del docente cancellato
        manager.addTeacher(rossi);
        manager.addTeacher(verdi);
        resManager.addReservation(reservationOf(rossi, LocalDate.of(2027, 1, 11), 9, 11));
        resManager.addReservation(reservationOf(verdi, LocalDate.of(2027, 1, 12), 9, 11));

        manager.deleteTeacher(rossi.getMailAddr());

        List<Reservation> left = resManager.getReservations();
        assertEquals(1, left.size());
        assertEquals(verdi.getMailAddr(), left.get(0).getTeacherMailAddr());
    }

    @Test
    void deleteTeacherTest4() throws Exception {
        manager.addTeacher(rossi);
        breakFile("teachers.txt");

        assertThrows(ArchiveWriteException.class, () -> manager.deleteTeacher(rossi.getMailAddr()));

        // Rollback: il docente e' stato reinserito
        assertEquals(Arrays.asList(rossi), manager.getTeachers());
    }

    @Test
    void countReservationsOfTest1() throws Exception {
        manager.addTeacher(rossi);

        assertEquals(0, manager.countReservationsOf(rossi));
    }

    @Test
    void countReservationsOfTest2() throws Exception {
        // Le occorrenze di una serie si contano una per una (4 lunedi' dal 4 al 25 gennaio 2027)
        manager.addTeacher(rossi);
        manager.addTeacher(verdi);
        resManager.addReservation(new Reservation(0, 1, classroom.getId(), rossi.getMailAddr(),
                "Analisi", "Lezione", LocalDate.of(2027, 1, 4), LocalTime.of(9, 0), LocalTime.of(11, 0),
                true, LocalDate.of(2027, 1, 25)));
        resManager.addReservation(reservationOf(verdi, LocalDate.of(2027, 1, 5), 9, 11));

        assertEquals(4, manager.countReservationsOf(rossi));
        assertEquals(1, manager.countReservationsOf(verdi));
    }

    @Test
    void countReservationsOfTest3() throws Exception {
        // null non deve contare tutte le prenotazioni
        manager.addTeacher(rossi);
        resManager.addReservation(reservationOf(rossi, LocalDate.of(2027, 1, 11), 9, 11));

        assertEquals(0, manager.countReservationsOf(null));
    }

    @Test
    void teacherRemovedFromAllTest1() throws Exception {
        // Dopo la cancellazione il docente non e' piu' cercabile
        manager.addTeacher(rossi);
        manager.deleteTeacher(rossi.getMailAddr());

        assertFalse(manager.getTeachers().contains(rossi));
        assertTrue(manager.findTeachers("Email", "rossi").isEmpty());
    }
}
