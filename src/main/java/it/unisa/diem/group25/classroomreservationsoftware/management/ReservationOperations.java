/**
 * @file ReservationOperations.java
 * @brief Operazioni disponibili sull'archivio delle prenotazioni.
 *
 * Una prenotazione ricorrente viene memorizzata come insieme di occorrenze
 * (una per settimana) che condividono lo stesso groupId. Ogni occorrenza è una
 * Reservation a sé stante, con un proprio id.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationOperations {

    /**
     * @brief Restituisce tutte le prenotazioni registrate.
     *
     * @post La lista è ordinata per data e ora di inizio (dalla più vicina alla più lontana).
     *
     * @return Lista delle prenotazioni (mai null).
     */
    List<Reservation> getReservations();

    /**
     * @brief Restituisce le prenotazioni di una certa aula e/o di un certo docente.
     *
     * Un parametro null significa "nessun filtro" su quel campo; se entrambi
     * sono null il risultato coincide con getReservations().
     *
     * @post La lista contiene solo prenotazioni che rispettano i filtri indicati, ordinate per data e ora di inizio.
     *
     * @param[in] classroom Aula per cui filtrare, oppure null.
     * @param[in] teacher Docente per cui filtrare, oppure null.
     * @return Lista delle prenotazioni trovate (vuota se nessuna corrisponde).
     */
    List<Reservation> findReservations(Classroom classroom, Teacher teacher);

    /**
     * @brief Registra una prenotazione, singola o ricorrente.
     *
     * Per una prenotazione ricorrente vengono controllate e create tutte le
     * occorrenze fino alla data di termine. L'operazione è atomica: se anche una
     * sola occorrenza è in conflitto non viene salvato nulla.
     *
     * @pre r non è null; aula e docente indicati sono registrati; l'ora di fine è 
     * successiva a quella di inizio; se la ricorrenza è attiva la data di
     * termine non precede la data della prenotazione.
     * @post Tutte le occorrenze sono nell'archivio, senza sovrapposizioni con
     * prenotazioni già presenti (né per l'aula né per il docente), e
     * l'archivio è salvato su file.
     *
     * @param[in] r Prenotazione da inserire.
     *
     * @throws ReservationOverlapException se l'aula o il docente sono già impegnati in una delle occorrenze.
     * @throws InvalidDataException se i dati della prenotazione non sono validi.
     * @throws ArchiveException se il salvataggio su file fallisce.
     */
    void addReservation(Reservation r) throws ReservationOverlapException, InvalidDataException, ArchiveException;

    /**
     * @brief Elimina una singola prenotazione (o una sola occorrenza di una serie).
     *
     * @pre Esiste una prenotazione con identificativo id.
     * @post La prenotazione non è più nell'archivio; le altre occorrenze della stessa serie, se presenti, restano invariate.
     *
     * @param[in] id Identificativo della prenotazione.
     *
     * @throws EntityNotFoundException se non esiste una prenotazione con quell'id.
     * @throws ArchiveException se il salvataggio su file fallisce.
     */
    void deleteReservation(int id) throws EntityNotFoundException, ArchiveException;

    /**
     * @brief Elimina le occorrenze di una serie ricorrente a partire da una data.
     *
     * @pre fromDate non è null.
     * @post Non restano nell'archivio occorrenze del gruppo groupId con data uguale o successiva a fromDate;
     * quelle precedenti non vengono toccate. Se il gruppo non esiste o non ha occorrenze future non cambia nulla.
     *
     * @param[in] groupId Identificativo della serie ricorrente.
     * @param[in] fromDate Prima data da cui cancellare (inclusa).
     * 
     * @throws ArchiveException se il salvataggio su file fallisce.
     */
    void deleteRecurringReservations(int groupId, LocalDate fromDate) throws ArchiveException;

    /**
     * @brief Cerca le aule libere in un giorno e in una fascia oraria.
     *
     * Un'aula è libera se nessuna prenotazione si sovrappone all'intervallo richiesto.
     *
     * @pre date, start ed end non sono null e start precede end.
     * @post Nessuna modifica all'archivio.
     *
     * @param[in] date Giorno di interesse.
     * @param[in] start Ora di inizio.
     * @param[in] end Ora di fine.
     * @return Aule libere, ordinate per nome e, a parità, per codice (lista vuota se non ce ne sono).
     *
     * @throws InvalidDataException se i parametri non rispettano la precondizione.
     */
    List<Classroom> getFreeClassrooms(LocalDate date, LocalTime start, LocalTime end) throws InvalidDataException;
}
