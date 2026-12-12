/**
 * @file ClassroomsArchiveManager.java
 * @brief Implementazione delle operazioni sulle aule.
 *
 * Esegue varie operazioni affinchè i dati rimangano coerenti
 * (unicità del codice, validazione, eliminazione a cascata delle prenotazioni)
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ClassroomsArchive;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ClassroomsArchiveManager implements ClassroomOperations {

    private final ClassroomsArchive archive;
    private final ReservationOperations resOps;

    /**
     * @brief Crea il manager.
     *
     * @pre archive e resOps non sono null.
     * @post Il manager è pronto all'uso.
     *
     * @param[in] archive Archivio in cui sono conservate le aule.
     * @param[in] resOps Operazioni sulle prenotazioni, usate per contare e rimuovere le prenotazioni di un'aula.
     */
    public ClassroomsArchiveManager(ClassroomsArchive archive, ReservationOperations resOps) {
        this.archive = archive;
        this.resOps = resOps;
    }

    /** {@inheritDoc} */
    @Override
    public List<Classroom> getClassrooms() {
        //creiamo una lista con dentro tutti i valori della mappa
        List<Classroom> result = new ArrayList<>(archive.getData().values());
        //li ordiniamo per nome e poi per codice (Classroom è comparable)
        Collections.sort(result);
        return result;
    }

    /** {@inheritDoc} */
    @Override
    public List<Classroom> findClassrooms(String criterion, String value) throws InvalidDataException {
        //se il campo della ricerca è vuoto mostriamo tutte le aule
        if (value.isEmpty()) {
            return getClassrooms();
        }
        //solo la capienza richiede un numero, lo convertiamo una volta sola prima del ciclo
        int number = 0;
        if (criterion.equals("Capacity")) {
            try {
                //convertiamo value in un intero usando parseint per poterlo assegnare a number
                number = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new InvalidDataException("La capienza deve essere un numero intero: " + value);
            }
        }
        //lista momentanea dove mettiamo solo le aule che corrispondono al filtro
        List<Classroom> result = new ArrayList<>();
        for (Classroom c : archive.getData().values()) {
            //usiamo match per verificare che un'aula venga trovata per sapere se aggiungere o meno alla fine qualcosa alla lista
            boolean match = false;
            if (criterion.equals("Name")) {
                //nome: l'aula deve contenere la stringa value nel campo del nome
                match = c.getName().toLowerCase().contains(value.toLowerCase());
            } else if (criterion.equals("Id")) {
                //id: l'aula deve contenere le cifre scritte nella stringa value nel campo dell'id
                match = String.valueOf(c.getId()).contains(value);
            } else if (criterion.equals("Capacity")) {
                //capienza minima: l'aula deve avere almeno quei posti
                match = c.getCapacity() >= number;
            }
            if (match) {
                //se viene trovata un'aula che rispetta i criteri procediamo ad aggiungerla alla lista da restituire
                result.add(c);
            }
        }
        Collections.sort(result);
        return result;
    }

    /** {@inheritDoc} */
    @Override
    public void addClassroom(Classroom c) throws DuplicateKeyException, InvalidDataException, ArchiveException {
        //eseguiamo un controllo che in caso di capienza nulla o negativa solleva un'eccezione
        if (c.getCapacity() <= 0) {
            throw new InvalidDataException("La capienza deve essere maggiore di zero.");
        }
        //creiamo una mappa dove mettere quella caricata dall'archivio
        Map<Integer, Classroom> data = archive.getData();
        //il codice deve essere univoco
        if (data.containsKey(c.getId())) {
            throw new DuplicateKeyException("Esiste già un'aula con il seguente codice: " + c.getId());
        }
        //inseriamo la nuova aula e salviamo, se il salvataggio fallisce togliamo l'aula appena inserita per sicurezza
        data.put(c.getId(), c);
        try {
            archive.save();
        } catch (ArchiveException e) {
            data.remove(c.getId());
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void updateClassroom(Classroom updated) throws EntityNotFoundException, InvalidDataException, ArchiveException {
        //eseguiamo un controllo che in caso di capienza nulla o negativa solleva un'eccezione
        if (updated.getCapacity() <= 0) {
            throw new InvalidDataException("La capienza deve essere maggiore di zero.");
        }
        //creiamo una mappa dove mettere quella caricata dall'archivio
        Map<Integer, Classroom> data = archive.getData();
        //salviamo l'aula che stiamo modificando così in caso possiamo ripristinarla
        Classroom previous = data.get(updated.getId());
        //solleviamo un'eccezione se non viene trovata alcuna classe con l'id uguale a quello dell'aula "updated"
        if (previous == null) {
            throw new EntityNotFoundException("Aula non trovata: " + updated.getId());
        }
        //sovrascriviamo l'aula (il codice non viene modificato) e salviamo
        //se il salvataggio non va a buon fine inserire nuovamente l'aula salvata in previous nella struttura dati per sicurezza (e sollevare un'eccezione)
        data.put(updated.getId(), updated);
        try {
            archive.save();
        } catch (ArchiveException e) {
            data.put(updated.getId(), previous);
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void deleteClassroom(int id) throws EntityNotFoundException, ArchiveException {
        //creiamo una mappa dove mettere quella caricata dall'archivio
        Map<Integer, Classroom> data = archive.getData();

        //prendiamo l'aula dalla mappa (cercandola grazie all'id) e verifichiamo che venga trovata (se null lanciamo un'eccezione)
        Classroom classroom = data.get(id);
        if (classroom == null) {
            throw new EntityNotFoundException("Aula non trovata: " + id);
        }
        //eliminiamo a cascata tutte le prenotazioni di questa aula
        for (Reservation r : resOps.findReservations(classroom, null)) {
            resOps.deleteReservation(r.getId());
        }
        //rimuoviamo l'aula e salviamo, se il salvataggio fallisce rimettiamo l'aula per sicurezza
        data.remove(id);
        try {
            archive.save();
        } catch (ArchiveException e) {
            data.put(id, classroom);
            throw e;
        }
    }

    /** {@inheritDoc} */
    @Override
    public int countReservationsOf(Classroom c) {
        //con null findReservations non filtrerebbe nulla e allora restituisce tutte le prenotazioni
        if (c == null) {
            return 0;
        }
        //usiamo l'interfaccia del manager delle prenotazioni per ridarci una lista contenente tutte le prenotazioni
        return resOps.findReservations(c, null).size();
    }
}
