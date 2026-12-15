/**
 * @file TeachersArchiveManager.java
 * @brief Implementazione delle operazioni sui docenti.
 *
 * Applica le regole di business (unicità dell'e-mail, eliminazione
 * a cascata delle prenotazioni) e delega la persistenza a TeachersArchive.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;
import it.unisa.diem.group25.classroomreservationsoftware.archive.TeachersArchive;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class TeachersArchiveManager implements TeacherOperations {

    private final TeachersArchive archive;
    private final ReservationOperations resOps;

    /**
     * @brief Crea il manager.
     *
     * @pre archive e resOps non sono null.
     * @post Il manager è pronto all'uso.
     *
     * @param[in] archive Archivio in cui sono conservati i docenti.
     * @param[in] resOps Operazioni sulle prenotazioni, usate per contare e rimuovere le prenotazioni di un docente.
     */
    public TeachersArchiveManager(TeachersArchive archive, ReservationOperations resOps) {
        this.archive = archive;
        this.resOps = resOps;
    }

    /** {@inheritDoc} */
    @Override
    public List<Teacher> getTeachers() {
        //creiamo una lista con dentro tutti i valori della mappa
        List<Teacher> result = new ArrayList<>(archive.getData().values());
        //con questo li ordiniamo siccome teachers è comparable
        Collections.sort(result);
        return result;
    }

    /** {@inheritDoc} */
    @Override
    public List<Teacher> findTeachers(String criterion, String value) {
        //controlliamo se il campo della ricerca è vuoto, in quel caso mostriamo tutti gli insegnanti
        if (value.isEmpty()) {
            return getTeachers();
        }

        //creiamo momentaneamente una lista dove andremo a mettere solo i docenti che corrispondono al filtro
        List<Teacher> result = new ArrayList<>();
        //per ogni docente nella mappa (ottenuta con getData da parte dell'archivio) eseguiamo la verifica
        for (Teacher t : archive.getData().values()) {
            //creiamo una stringa (inizialmente nulla) in cui salvare il campo di ogni docente che sta venendo filtrato
            String filter = null;
            //se il criterio è il cognome allora mettiamo il cognome nella stringa altrimenti se è email mettiamo la mail
            if (criterion.equals("LastName")) {
                filter = t.getLastName();
            } else if (criterion.equals("Email")) {
                filter = t.getMailAddr();
            }
            //se c'è un filtro e contemporaneamente il campo (salvato in filter) del docente contiene il valore inserito dall'utente
            //allora vuol dire che il docente rientra nel filtro e va aggiunto alla lista che abbiamo creato all'inizio per restituirla poi
            if (filter != null && filter.toLowerCase().contains(value.toLowerCase())) {
                result.add(t);
            }
        }
        //ordiniamo il risultato così da mostrare i docenti filtrati in maniera ordinata
        Collections.sort(result);
        return result;
    }

    /** {@inheritDoc} */
    @Override
    public void addTeacher(Teacher t) throws DuplicateKeyException, ArchiveException {
        //creiamo una mappa dove mettere quella caricata dall'archivio
        Map<String, Teacher> data = archive.getData();
        //controlliamo se non ci siano altri docenti con la stessa mail (deve essere univoca)
        if (data.containsKey(t.getMailAddr())) {
            throw new DuplicateKeyException("Esiste già un docente con la seguente mail: " + t.getMailAddr());
        }
        //inseriamo la nuova coppia nella mappa (t nuovo docente e la mail di t come chiave) facendo attenzione che l'archivio salvi correttamente
        data.put(t.getMailAddr(), t);
        try {
            archive.save();
        } catch (ArchiveException e) {
            //se l'archivio non dovesse salvare correttamente per una questione di sicurezza rimuoviamo l'elemento che abbiamo aggiunto dalla mappa
            data.remove(t.getMailAddr());
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void updateTeacher(Teacher updated) throws EntityNotFoundException, ArchiveException {
        //creiamo una mappa dove mettere quella caricata dall'archivio
        Map<String, Teacher> data = archive.getData();
        //salviamo il docente che stiamo modificando così in caso possiamo ripristinarlo
        Teacher previous = data.get(updated.getMailAddr());
        //se per quella mail non viene riscontrato nessun docente sollevare un'eccezione not found
        if (previous == null) {
            throw new EntityNotFoundException("Docente non trovato: " + updated.getMailAddr());
        }
        //inserire con put (sovrascrivendo) il docente nella mappa presa dall'archivio e fare attenzione che si salvi con successo
        //se il salvataggio non va a buon fine inserire nuovamente il docente salvato in previous nella struttura dati per sicurezza (e sollevare un'eccezione)
        data.put(updated.getMailAddr(), updated);
        try {
            archive.save();
        } catch (ArchiveException e) {
            data.put(updated.getMailAddr(), previous);
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void deleteTeacher(String email) throws EntityNotFoundException, ArchiveException {
        //creiamo una mappa dove mettere quella caricata dall'archivio
        Map<String, Teacher> data = archive.getData();

        //prendiamo il docente dalla mappa (cercandolo grazie alla mail) e verifichiamo che venga trovato (se null lanciamo un'eccezione)
        Teacher teacher = data.get(email);
        if (teacher == null) {
            throw new EntityNotFoundException("Docente non trovato: " + email);
        }
        //ora dobbiamo eliminare a cascata tutte le prenotazioni che contengono questo docente come responsabile
        for (Reservation r : resOps.findReservations(null, teacher)) {
            resOps.deleteReservation(r.getId());
        }
        //rimuoviamo dalla struttura dati a questo punto il docente e procediamo a salvare l'archivio aggiornato
        //attenzione al salvataggio, se non funziona per motivi di sicurezza andiamo a rimettere l'insegnante (è ancora salvato in teacher)
        data.remove(email);
        try {
            archive.save();
        } catch (ArchiveException e) {
            data.put(email, teacher);
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public int countReservationsOf(Teacher t) {
        //controlliamo che il docente passato non sia nullo
        if (t == null) {
            return 0;
        }
        //usiamo l'interfaccia del manager delle prenotazioni per ridarci una lista contenente tutte le prenotazioni
        return resOps.findReservations(null, t).size();
    }
}
