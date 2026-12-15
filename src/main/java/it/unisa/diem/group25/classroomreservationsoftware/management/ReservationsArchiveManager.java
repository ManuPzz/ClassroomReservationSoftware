/**
 * @file ReservationsArchiveManager.java
 * @brief Implementazione delle operazioni sulle prenotazioni.
 *
 * Contiene la logica più delicata del sistema: controllo delle sovrapposizioni
 * (per aula e per docente), generazione delle occorrenze di una serie ricorrente
 * e calcolo delle aule libere.
 *
 * Per verificare che aule e docenti citati in una prenotazione esistano, e per
 * elencare le aule libere, il manager legge direttamente gli archivi di aule e
 * docenti invece di passare dai rispettivi manager: in questo modo si evita una
 * dipendenza circolare, perché i manager di docenti e aule usano a loro volta
 * ReservationOperations.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ReservationsArchive;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ClassroomsArchive;
import it.unisa.diem.group25.classroomreservationsoftware.archive.TeachersArchive;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ReservationsArchiveManager implements ReservationOperations {

    private final ReservationsArchive archive;
    private final ClassroomsArchive classroomsArchive;
    private final TeachersArchive teachersArchive;

    /**
     * @brief Crea il manager.
     *
     * @pre Nessun parametro è null.
     * @post Il manager è pronto all'uso.
     *
     * @param[in] archive Archivio delle prenotazioni.
     * @param[in] classroomsArchive Archivio delle aule (sola lettura).
     * @param[in] teachersArchive Archivio dei docenti (sola lettura).
     */
    public ReservationsArchiveManager(ReservationsArchive archive, ClassroomsArchive classroomsArchive, TeachersArchive teachersArchive) {
        this.archive = archive;
        this.classroomsArchive = classroomsArchive;
        this.teachersArchive = teachersArchive;
    }

    /** {@inheritDoc} */
    @Override
    public List<Reservation> getReservations() {
        //il TreeSet è già ordinato per data e ora, quindi la copia mantiene l'ordine
        return new ArrayList<>(archive.getData());
    }

    /** {@inheritDoc} */
    @Override
    public List<Reservation> findReservations(Classroom classroom, Teacher teacher) {
        //creiamo la lista da restituire come risultato
        List<Reservation> result = new ArrayList<>();
        //per ogni prenotazioni dobbiamo verificare che sia stata fatta dal docente o per l'aula inserita nei parametri
        for (Reservation r : archive.getData()) {
            //un parametro null significa nessun filtro su quel campo
            boolean classroomOk = classroom == null || r.getClassroomID() == classroom.getId();
            boolean teacherOk = teacher == null || r.getTeacherMailAddr().equals(teacher.getMailAddr());
            //se entrambi i filtri sono rispettati allora viene aggiunta alla lista
            if (classroomOk && teacherOk) {
                result.add(r);
            }
        }
        return result;
    }

    /** {@inheritDoc} */
    @Override
    public void addReservation(Reservation r) throws ReservationOverlapException, InvalidDataException, ArchiveException {
        //facciamo un controllo per vedere se l'aula e il docente inseriti nella prenotazione sono registrati
        if (!classroomsArchive.getData().containsKey(r.getClassroomID())) {
            throw new InvalidDataException("Aula non registrata: " + r.getClassroomID());
        }
        if (!teachersArchive.getData().containsKey(r.getTeacherMailAddr())) {
            throw new InvalidDataException("Docente non registrato: " + r.getTeacherMailAddr());
        }
        //l'ora di fine deve essere dopo quella di inizio
        if (!r.getEndTime().isAfter(r.getStartTime())) {
            throw new InvalidDataException("L'ora di fine deve essere dopo quella di inizio.");
        }
        //se la prenotazione è ricorrente la data di termine deve essere presente e non può precedere la data della prenotazione
        if (r.isWeekRecurrence() && (r.getWeekRecurrenceEndDate() == null
                || r.getWeekRecurrenceEndDate().isBefore(r.getReservationDate()))) {
            throw new InvalidDataException("La data di termine della ricorrenza non è valida.");
        }
        //salviamo in un set la struttura dati che contiene le prenotazioni prendendola dall'archivio
        Set<Reservation> data = archive.getData();
        //salviamo in "lastDate" la data dell'ultima occorrenza a seconda di se la prenotazione è ricorrente o meno
        LocalDate lastDate = r.isWeekRecurrence() ? r.getWeekRecurrenceEndDate() : r.getReservationDate();
        //il nuovo id è il più grande già presente + 1
        int nextId = 1;
        for (Reservation e : data) {
            if (e.getId() >= nextId) {
                nextId = e.getId() + 1;
            }
        }
        //tutte le occorrenze della serie condividono il groupId della prenotazione passata come parametro
        int groupId = r.getGroupId();
        //creiamo una lista in cui mettere momentaneamente tutte le prenotazioni da aggiungere
        List<Reservation> toAdd = new ArrayList<>();
        int id = nextId;
        for (LocalDate d = r.getReservationDate(); !d.isAfter(lastDate); d = d.plusWeeks(1)) {
            for (Reservation e : data) {
                //due prenotazioni si sovrappongono se sono nello stesso giorno e contemporaneamente le fasce orarie si sovrappongono
                boolean overlap = e.getReservationDate().equals(d) && e.getStartTime().isBefore(r.getEndTime()) && r.getStartTime().isBefore(e.getEndTime());
                if (overlap && e.getClassroomID() == r.getClassroomID()) {
                    throw new ReservationOverlapException("Aula già prenotata il " + d + " in quella fascia oraria.");
                }
                if (overlap && e.getTeacherMailAddr().equals(r.getTeacherMailAddr())) {
                    throw new ReservationOverlapException("Il docente è già impegnato il " + d + " in quella fascia oraria.");
                }
            }
            //Creiamo una nuova prenotazione con id e data differenti dalla precedente
            toAdd.add(new Reservation(id, groupId, r.getClassroomID(), r.getTeacherMailAddr(), r.getActivityName(), r.getActivityType(), d, r.getStartTime(), r.getEndTime(), r.isWeekRecurrence(), r.getWeekRecurrenceEndDate()));
            id++;
        }
        //a questo punto non dovrebbe essersi verificato nessun conflitto, quindi aggiungiamo tutte le occorrenze insieme e salviamo
        //se il salvataggio fallisce le rimuoviamo tutte per garantire sicurezza
        data.addAll(toAdd);
        try {
            archive.save();
        } catch (ArchiveException e) {
            data.removeAll(toAdd);
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void deleteReservation(int id) throws EntityNotFoundException, ArchiveException {
        //salviamo in un set la struttura dati che contiene le prenotazioni prendendola dall'archivio
        Set<Reservation> data = archive.getData();

        //cerchiamo la prenotazione con l'id passato come parametro, appena lo troviamo usciamo dal ciclo
        Reservation found = null;
        for (Reservation r : data) {
            if (r.getId() == id) {
                found = r;
                break;
            }
        }
        //se non la troviamo solleviamo un'eccezione
        if (found == null) {
            throw new EntityNotFoundException("Prenotazione non trovata.");
        }
        //la rimuoviamo e salviamo, se il salvataggio fallisce la rimettiamo per sicurezza
        data.remove(found);
        try {
            archive.save();
        } catch (ArchiveException e) {
            data.add(found);
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void deleteRecurringReservations(int groupId, LocalDate fromDate) throws ArchiveException {
        //salviamo in un set la struttura dati che contiene le prenotazioni prendendola dall'archivio
        Set<Reservation> data = archive.getData();

        //creiamo una lista in cui salvare tutte le prenotazioni del gruppo (groupId) con data uguale o successiva a fromDate
        List<Reservation> group = new ArrayList<>();
        for (Reservation r : data) {
            if (r.getGroupId() == groupId && !r.getReservationDate().isBefore(fromDate)) {
                group.add(r);
            }
        }
        //se la lista è vuota facciamo return
        if (group.isEmpty()) {
            return;
        }
        //le rimuoviamo e salviamo, se il salvataggio fallisce le rimettiamo tutte e lanciamo un'eccezione
        data.removeAll(group);
        try {
            archive.save();
        } catch (ArchiveException e) {
            data.addAll(group);
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Classroom> getFreeClassrooms(LocalDate date, LocalTime start, LocalTime end) throws InvalidDataException{
        //facciamo un breve controllo nel caso in cui sia fatta la ricerca di un'aula libera da un'ora di inizio posta dopo quella di fine
        if (!end.isAfter(start)) {
            throw new InvalidDataException("L'ora di fine deve essere dopo quella di inizio.");
        }
        //creiamo la lista che andremo a restituire e ripetiamo il ciclo per ogni aula presente nell'archivio
        List<Classroom> result = new ArrayList<>();
        for (Classroom c : classroomsArchive.getData().values()) {
            //l'aula è libera finché non troviamo una prenotazione che la occupa nella fascia richiesta
            boolean free = true;
            //ora per questa data aula controlliamo che tra le sue prenotazione non ci sia una che invalidi il criterio richiesto per essere ritenuta libera
            for (Reservation r : archive.getData()) {
                if (r.getClassroomID() == c.getId() && r.getReservationDate().equals(date) && r.getStartTime().isBefore(end) && start.isBefore(r.getEndTime())) {
                    free = false;
                    break;
                }
            }
            //se l'aula è libera la aggiungiamo alla lista
            if (free) {
                result.add(c);
            }
        }
        //ordiniamo la lista del risultato e inviamo la lista con tutte le aule che risultano libere
        Collections.sort(result);
        return result;
    }
}
