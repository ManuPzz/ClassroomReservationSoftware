package it.unisa.diem.group25.classroomreservationsoftware.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

public class ReservationsArchiveManagerTests {

    @TempDir
    Path tempDir;

    private final Classroom magna = new Classroom(1, "Aula Magna", "B1", 0, 200);
    private final Classroom lab = new Classroom(2, "Laboratorio", "B2", 1, 50);
    private final Teacher rossi = new Teacher("Mario", "Rossi", "m.rossi@studenti.unisa.it");
    private final Teacher verdi = new Teacher("Anna", "Verdi", "a.verdi@studenti.unisa.it");

    // 4 gennaio 2027 e' un lunedi'
    private final LocalDate monday = LocalDate.of(2027, 1, 4);

    private FileArchiveStorage storage;
    private ReservationsArchive archive;
    private ReservationsArchiveManager manager;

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

        TeachersArchive teachersArchive = new TeachersArchive(storage);
        ClassroomsArchive classroomsArchive = new ClassroomsArchive(storage);
        archive = new ReservationsArchive(storage);
        manager = new ReservationsArchiveManager(archive, classroomsArchive, teachersArchive);

        // Aule e docenti registrati direttamente negli archivi
        classroomsArchive.getData().put(magna.getId(), magna);
        classroomsArchive.getData().put(lab.getId(), lab);
        teachersArchive.getData().put(rossi.getMailAddr(), rossi);
        teachersArchive.getData().put(verdi.getMailAddr(), verdi);
    }

    // Sostituisce il file con una cartella, cosi' la scrittura fallisce
    private void breakFile(String name) throws IOException {
        Files.delete(tempDir.resolve(name));
        Files.createDirectory(tempDir.resolve(name));
    }

    // Prenotazione singola: id e groupId li passa chi la crea (l'id viene riassegnato dal manager)
    private Reservation single(int groupId, Classroom room, Teacher teacher, LocalDate date, int start, int end) {
        return new Reservation(0, groupId, room.getId(), teacher.getMailAddr(), "Analisi", "Lezione",
                date, LocalTime.of(start, 0), LocalTime.of(end, 0));
    }

    // Prenotazione ricorrente ogni settimana fino a endDate (incluso)
    private Reservation weekly(int groupId, Classroom room, Teacher teacher, LocalDate date,
                               int start, int end, LocalDate endDate) {
        return new Reservation(0, groupId, room.getId(), teacher.getMailAddr(), "Analisi", "Lezione",
                date, LocalTime.of(start, 0), LocalTime.of(end, 0), true, endDate);
    }

    @Test
    void getReservationsTest1() {
        assertTrue(manager.getReservations().isEmpty());
    }

    @Test
    void getReservationsTest2() throws Exception {
        // Ordine per data, indipendente da quello di inserimento
        manager.addReservation(single(1, magna, rossi, monday.plusDays(7), 9, 11));
        manager.addReservation(single(2, magna, rossi, monday, 9, 11));

        List<Reservation> result = manager.getReservations();

        assertEquals(monday, result.get(0).getReservationDate());
        assertEquals(monday.plusDays(7), result.get(1).getReservationDate());
    }

    @Test
    void getReservationsTest3() throws Exception {
        // Nello stesso giorno l'ordine e' per ora di inizio (FI 3.3), non per inserimento
        manager.addReservation(single(1, magna, rossi, monday, 14, 16));
        manager.addReservation(single(2, lab, verdi, monday, 9, 11));

        List<Reservation> result = manager.getReservations();

        assertEquals(LocalTime.of(9, 0), result.get(0).getStartTime());
        assertEquals(LocalTime.of(14, 0), result.get(1).getStartTime());
    }

    @Test
    void getReservationsTest4() throws Exception {
        // La lista restituita e' una copia: modificarla non tocca l'archivio
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        manager.getReservations().clear();

        assertEquals(1, manager.getReservations().size());
    }

    @Test
    void findReservationsTest1() throws Exception {
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        manager.addReservation(single(2, lab, verdi, monday, 9, 11));

        // Nessun filtro: tutte
        assertEquals(2, manager.findReservations(null, null).size());
    }

    @Test
    void findReservationsTest2() throws Exception {
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        manager.addReservation(single(2, lab, verdi, monday, 9, 11));

        List<Reservation> result = manager.findReservations(lab, null);

        assertEquals(1, result.size());
        assertEquals(lab.getId(), result.get(0).getClassroomID());
    }

    @Test
    void findReservationsTest3() throws Exception {
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        manager.addReservation(single(2, lab, verdi, monday, 9, 11));

        List<Reservation> result = manager.findReservations(null, rossi);

        assertEquals(1, result.size());
        assertEquals(rossi.getMailAddr(), result.get(0).getTeacherMailAddr());
    }

    @Test
    void findReservationsTest4() throws Exception {
        // Entrambi i filtri: serve che siano rispettati tutti e due
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        manager.addReservation(single(2, lab, verdi, monday, 9, 11));

        assertEquals(1, manager.findReservations(magna, rossi).size());
        assertTrue(manager.findReservations(magna, verdi).isEmpty());
    }

    @Test
    void findReservationsTest5() throws Exception {
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        // Aula senza prenotazioni
        assertTrue(manager.findReservations(lab, null).isEmpty());
    }

    @Test
    void addReservationTest1() throws Exception {
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        List<Reservation> result = manager.getReservations();
        assertEquals(1, result.size());
        assertEquals(monday, result.get(0).getReservationDate());
        assertEquals(magna.getId(), result.get(0).getClassroomID());
        // La prenotazione e' stata scritta su file
        assertEquals(1, new ReservationsArchive(storage).getData().size());
    }

    @Test
    void addReservationTest2() throws Exception {
        // Ricorrente dal 4 al 25 gennaio: 4 occorrenze (4, 11, 18, 25), termine incluso
        manager.addReservation(weekly(7, magna, rossi, monday, 9, 11, monday.plusWeeks(3)));

        List<Reservation> result = manager.getReservations();
        assertEquals(4, result.size());
        for (int i = 0; i < 4; i++) {
            assertEquals(monday.plusWeeks(i), result.get(i).getReservationDate());
        }
    }

    @Test
    void addReservationTest3() throws Exception {
        // Le occorrenze hanno id diversi e lo stesso groupId passato con la prenotazione
        manager.addReservation(weekly(7, magna, rossi, monday, 9, 11, monday.plusWeeks(3)));

        Set<Integer> ids = new HashSet<>();
        for (Reservation r : manager.getReservations()) {
            ids.add(r.getId());
            assertEquals(7, r.getGroupId());
            assertTrue(r.isWeekRecurrence());
            assertEquals(monday.plusWeeks(3), r.getWeekRecurrenceEndDate());
        }
        assertEquals(4, ids.size());
    }

    @Test
    void addReservationTest4() throws Exception {
        // Data di termine uguale alla data: una sola occorrenza
        manager.addReservation(weekly(1, magna, rossi, monday, 9, 11, monday));

        assertEquals(1, manager.getReservations().size());
    }

    @Test
    void addReservationTest5() throws Exception {
        // Due prenotazioni successive non devono avere lo stesso id
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        manager.addReservation(single(2, magna, rossi, monday, 12, 13));

        List<Reservation> result = manager.getReservations();
        assertEquals(2, result.size());
        assertNotEquals(result.get(0).getId(), result.get(1).getId());
    }

    @Test
    void addReservationTest6() throws Exception {
        // Stessa aula, fasce che si sovrappongono
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        assertThrows(ReservationOverlapException.class,
                () -> manager.addReservation(single(2, magna, verdi, monday, 10, 12)));
        assertEquals(1, manager.getReservations().size());
    }

    @Test
    void addReservationTest7() throws Exception {
        // Stesso docente in due aule diverse nella stessa fascia
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        assertThrows(ReservationOverlapException.class,
                () -> manager.addReservation(single(2, lab, rossi, monday, 10, 12)));
        assertEquals(1, manager.getReservations().size());
    }

    @Test
    void addReservationTest8() throws Exception {
        // Fasce adiacenti (9-11 e 11-13): nessun conflitto
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        manager.addReservation(single(2, magna, rossi, monday, 11, 13));

        assertEquals(2, manager.getReservations().size());
    }

    @Test
    void addReservationTest9() throws Exception {
        // Stessa fascia ma giorno diverso: nessun conflitto
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        manager.addReservation(single(2, magna, rossi, monday.plusDays(1), 9, 11));

        assertEquals(2, manager.getReservations().size());
    }

    @Test
    void addReservationTest10() throws Exception {
        // Aule e docenti diversi nella stessa fascia: nessun conflitto
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        manager.addReservation(single(2, lab, verdi, monday, 9, 11));

        assertEquals(2, manager.getReservations().size());
    }

    @Test
    void addReservationTest11() throws Exception {
        // Una fascia contenuta in un'altra si sovrappone comunque
        manager.addReservation(single(1, magna, rossi, monday, 9, 13));

        assertThrows(ReservationOverlapException.class,
                () -> manager.addReservation(single(2, magna, verdi, monday, 10, 11)));
    }

    @Test
    void addReservationTest12() throws Exception {
        // Atomicita': la terza occorrenza (18 gennaio) e' in conflitto, quindi non si salva nulla
        manager.addReservation(single(1, magna, verdi, monday.plusWeeks(2), 9, 11));

        assertThrows(ReservationOverlapException.class,
                () -> manager.addReservation(weekly(2, magna, rossi, monday, 9, 11, monday.plusWeeks(3))));

        assertEquals(1, manager.getReservations().size());
        assertEquals(1, new ReservationsArchive(storage).getData().size());
    }

    @Test
    void addReservationTest13() throws Exception {
        // Il conflitto del docente su una occorrenza successiva blocca l'intera serie
        manager.addReservation(single(1, lab, rossi, monday.plusWeeks(1), 9, 11));

        assertThrows(ReservationOverlapException.class,
                () -> manager.addReservation(weekly(2, magna, rossi, monday, 9, 11, monday.plusWeeks(2))));

        assertEquals(1, manager.getReservations().size());
    }

    @Test
    void addReservationTest14() {
        Classroom unknown = new Classroom(99, "Fantasma", "B1", 0, 10);

        assertThrows(InvalidDataException.class,
                () -> manager.addReservation(single(1, unknown, rossi, monday, 9, 11)));
        assertTrue(manager.getReservations().isEmpty());
    }

    @Test
    void addReservationTest15() {
        Teacher unknown = new Teacher("Non", "Registrato", "x@studenti.unisa.it");

        assertThrows(InvalidDataException.class,
                () -> manager.addReservation(single(1, magna, unknown, monday, 9, 11)));
        assertTrue(manager.getReservations().isEmpty());
    }

    @Test
    void addReservationTest16() {
        // Ora di fine prima di quella di inizio
        assertThrows(InvalidDataException.class,
                () -> manager.addReservation(single(1, magna, rossi, monday, 11, 9)));
        assertTrue(manager.getReservations().isEmpty());
    }

    @Test
    void addReservationTest17() {
        // Ora di fine uguale a quella di inizio
        assertThrows(InvalidDataException.class,
                () -> manager.addReservation(single(1, magna, rossi, monday, 9, 9)));
    }

    @Test
    void addReservationTest18() {
        // Ricorrente senza data di termine
        assertThrows(InvalidDataException.class,
                () -> manager.addReservation(weekly(1, magna, rossi, monday, 9, 11, null)));
        assertTrue(manager.getReservations().isEmpty());
    }

    @Test
    void addReservationTest19() {
        // Data di termine precedente alla data della prenotazione
        assertThrows(InvalidDataException.class,
                () -> manager.addReservation(weekly(1, magna, rossi, monday, 9, 11, monday.minusDays(1))));
        assertTrue(manager.getReservations().isEmpty());
    }

    @Test
    void addReservationTest20() throws Exception {
        breakFile("reservations.txt");

        assertThrows(ArchiveWriteException.class,
                () -> manager.addReservation(weekly(1, magna, rossi, monday, 9, 11, monday.plusWeeks(3))));

        // Rollback: nessuna occorrenza deve essere rimasta in memoria
        assertTrue(manager.getReservations().isEmpty());
    }

    @Test
    void deleteReservationTest1() throws Exception {
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        manager.addReservation(single(2, lab, verdi, monday, 9, 11));
        int idToDelete = manager.findReservations(magna, null).get(0).getId();

        manager.deleteReservation(idToDelete);

        List<Reservation> result = manager.getReservations();
        assertEquals(1, result.size());
        assertEquals(lab.getId(), result.get(0).getClassroomID());
        assertEquals(1, new ReservationsArchive(storage).getData().size());
    }

    @Test
    void deleteReservationTest2() {
        assertThrows(EntityNotFoundException.class, () -> manager.deleteReservation(999));
    }

    @Test
    void deleteReservationTest3() throws Exception {
        // Si elimina una sola occorrenza: le altre della serie restano
        manager.addReservation(weekly(5, magna, rossi, monday, 9, 11, monday.plusWeeks(3)));
        int idToDelete = manager.getReservations().get(1).getId();

        manager.deleteReservation(idToDelete);

        List<Reservation> result = manager.getReservations();
        assertEquals(3, result.size());
        for (Reservation r : result) {
            assertNotEquals(idToDelete, r.getId());
        }
    }

    @Test
    void deleteReservationTest4() throws Exception {
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        int id = manager.getReservations().get(0).getId();
        breakFile("reservations.txt");

        assertThrows(ArchiveWriteException.class, () -> manager.deleteReservation(id));

        // Rollback: la prenotazione e' stata reinserita
        assertEquals(1, manager.getReservations().size());
    }

    @Test
    void deleteReservationTest5() throws Exception {
        // Dopo la cancellazione l'aula torna prenotabile nella stessa fascia
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        manager.deleteReservation(manager.getReservations().get(0).getId());

        manager.addReservation(single(2, magna, verdi, monday, 9, 11));

        assertEquals(1, manager.getReservations().size());
    }

    @Test
    void deleteRecurringReservationsTest1() throws Exception {
        // Dalla terza occorrenza (18 gennaio) in poi: restano 4 e 11 gennaio
        manager.addReservation(weekly(5, magna, rossi, monday, 9, 11, monday.plusWeeks(3)));

        manager.deleteRecurringReservations(5, monday.plusWeeks(2));

        List<Reservation> result = manager.getReservations();
        assertEquals(2, result.size());
        assertEquals(monday, result.get(0).getReservationDate());
        assertEquals(monday.plusWeeks(1), result.get(1).getReservationDate());
        assertEquals(2, new ReservationsArchive(storage).getData().size());
    }

    @Test
    void deleteRecurringReservationsTest2() throws Exception {
        // Dalla prima data: viene eliminata tutta la serie
        manager.addReservation(weekly(5, magna, rossi, monday, 9, 11, monday.plusWeeks(3)));

        manager.deleteRecurringReservations(5, monday);

        assertTrue(manager.getReservations().isEmpty());
    }

    @Test
    void deleteRecurringReservationsTest3() throws Exception {
        // Le serie con un altro groupId non vengono toccate
        manager.addReservation(weekly(5, magna, rossi, monday, 9, 11, monday.plusWeeks(1)));
        manager.addReservation(weekly(6, lab, verdi, monday, 9, 11, monday.plusWeeks(1)));

        manager.deleteRecurringReservations(5, monday);

        List<Reservation> result = manager.getReservations();
        assertEquals(2, result.size());
        for (Reservation r : result) {
            assertEquals(6, r.getGroupId());
        }
    }

    @Test
    void deleteRecurringReservationsTest4() throws Exception {
        // Gruppo inesistente: non cambia nulla e non lancia eccezioni
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        manager.deleteRecurringReservations(999, monday);

        assertEquals(1, manager.getReservations().size());
    }

    @Test
    void deleteRecurringReservationsTest5() throws Exception {
        // Data successiva a tutte le occorrenze: non cambia nulla
        manager.addReservation(weekly(5, magna, rossi, monday, 9, 11, monday.plusWeeks(1)));

        manager.deleteRecurringReservations(5, monday.plusWeeks(10));

        assertEquals(2, manager.getReservations().size());
    }

    @Test
    void deleteRecurringReservationsTest6() throws Exception {
        manager.addReservation(weekly(5, magna, rossi, monday, 9, 11, monday.plusWeeks(3)));
        breakFile("reservations.txt");

        assertThrows(ArchiveWriteException.class,
                () -> manager.deleteRecurringReservations(5, monday));

        // Rollback: sono state reinserite tutte le occorrenze
        assertEquals(4, manager.getReservations().size());
    }

    @Test
    void getFreeClassroomsTest1() throws Exception {
        // Nessuna prenotazione: tutte libere, ordinate per nome
        List<Classroom> result = manager.getFreeClassrooms(monday, LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertEquals(Arrays.asList(magna, lab), result);
    }

    @Test
    void getFreeClassroomsTest2() throws Exception {
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        List<Classroom> result = manager.getFreeClassrooms(monday, LocalTime.of(10, 0), LocalTime.of(12, 0));

        assertEquals(Arrays.asList(lab), result);
    }

    @Test
    void getFreeClassroomsTest3() throws Exception {
        // Fasce adiacenti: l'aula risulta libera
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        List<Classroom> result = manager.getFreeClassrooms(monday, LocalTime.of(11, 0), LocalTime.of(13, 0));

        assertEquals(Arrays.asList(magna, lab), result);
    }

    @Test
    void getFreeClassroomsTest4() throws Exception {
        // Altro giorno: l'aula risulta libera
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        List<Classroom> result = manager.getFreeClassrooms(monday.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertEquals(Arrays.asList(magna, lab), result);
    }

    @Test
    void getFreeClassroomsTest5() throws Exception {
        // Tutte occupate: lista vuota
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));
        manager.addReservation(single(2, lab, verdi, monday, 9, 11));

        assertTrue(manager.getFreeClassrooms(monday, LocalTime.of(9, 0), LocalTime.of(11, 0)).isEmpty());
    }

    @Test
    void getFreeClassroomsTest6() throws Exception {
        // Una fascia richiesta piu' ampia che contiene la prenotazione
        manager.addReservation(single(1, magna, rossi, monday, 10, 11));

        List<Classroom> result = manager.getFreeClassrooms(monday, LocalTime.of(9, 0), LocalTime.of(12, 0));

        assertEquals(Arrays.asList(lab), result);
    }

    @Test
    void getFreeClassroomsTest7() {
        assertThrows(InvalidDataException.class,
                () -> manager.getFreeClassrooms(monday, LocalTime.of(11, 0), LocalTime.of(9, 0)));
    }

    @Test
    void getFreeClassroomsTest8() {
        assertThrows(InvalidDataException.class,
                () -> manager.getFreeClassrooms(monday, LocalTime.of(9, 0), LocalTime.of(9, 0)));
    }

    @Test
    void getFreeClassroomsTest9() throws Exception {
        // La ricerca non modifica l'archivio
        manager.addReservation(single(1, magna, rossi, monday, 9, 11));

        manager.getFreeClassrooms(monday, LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertEquals(1, manager.getReservations().size());
    }
}
