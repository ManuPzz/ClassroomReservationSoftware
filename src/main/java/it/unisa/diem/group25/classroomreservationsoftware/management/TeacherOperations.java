/**
 * @file TeacherOperations.java
 * @brief Operazioni disponibili sull'archivio dei docenti.
 *
 * Il docente è identificato dalla propria e-mail istituzionale, che è univoca.
 * L'eliminazione di un docente comporta anche l'eliminazione delle sue
 * prenotazioni (la conferma all'utente è responsabilità dell'interfaccia grafica,
 * che può usare countReservationsOf() per sapere se serve).
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

import java.util.List;

public interface TeacherOperations {

    /**
     * @brief Restituisce tutti i docenti registrati.
     *
     * @post La lista è ordinata per cognome e poi per nome; è vuota se non ci sono docenti.
     *
     * @return Lista dei docenti (mai null).
     */
    List<Teacher> getTeachers();

    /**
     * @brief Cerca i docenti che soddisfano un criterio.
     *
     * @pre criterion è il criterio usato per il filtro (nome o mail); value non è null né vuoto.
     * @post La lista contiene solo i docenti corrispondenti, ordinati per cognome e nome.
     *
     * @param[in] criterion Campo su cui filtrare.
     * @param[in] value Testo da cercare.
     * @return Lista dei docenti trovati (vuota se nessuno corrisponde).
     *
     * @throws InvalidDataException se il criterio non è riconosciuto o il valore è vuoto.
     */
    List<Teacher> findTeachers(String criterion, String value) throws InvalidDataException;

    /**
     * @brief Registra un nuovo docente.
     *
     * @pre t non è null; nome, cognome ed e-mail sono valorizzati e l'e-mail ha formato valido.
     * @post Il docente è presente nell'archivio e l'archivio è salvato su file.
     *
     * @param[in] t Docente da inserire.
     *
     * @throws DuplicateKeyException se esiste già un docente con la stessa e-mail.
     * @throws InvalidDataException se i dati del docente non sono validi.
     */
    void addTeacher(Teacher t) throws DuplicateKeyException, InvalidDataException;

    /**
     * @brief Modifica i dati di un docente.
     *
     * L'e-mail può essere cambiata; in tal caso le prenotazioni del docente
     * continuano a riferirsi a lui con la nuova e-mail.
     *
     * @pre Esiste un docente con e-mail oldEmail; updated contiene dati validi.
     * @post Il docente è sostituito da updated e l'archivio è salvato su file.
     *
     * @param[in] oldEmail E-mail con cui il docente è attualmente registrato.
     * @param[in] updated Nuovi dati del docente.
     *
     * @throws EntityNotFoundException se non esiste un docente con e-mail oldEmail.
     * @throws DuplicateKeyException se la nuova e-mail è già usata da un altro docente.
     * @throws InvalidDataException se i nuovi dati non sono validi.
     */
    void updateTeacher(String oldEmail, Teacher updated) throws DuplicateKeyException, EntityNotFoundException, InvalidDataException;

    /**
     * @brief Elimina un docente e tutte le sue prenotazioni.
     *
     * @pre Esiste un docente con e-mail email.
     * @post Il docente e le prenotazioni a lui associate non sono più nell'archivio.
     *
     * @param[in] email E-mail del docente da eliminare.
     *
     * @throws EntityNotFoundException se non esiste un docente con quella e-mail.
     */
    void deleteTeacher(String email) throws EntityNotFoundException;

    /**
     * @brief Conta le prenotazioni (occorrenze comprese) associate a un docente.
     *
     * @pre t non è null.
     * @post Nessuna modifica all'archivio.
     *
     * @param[in] t Docente di cui contare le prenotazioni.
     * @return Numero di prenotazioni del docente (0 se non ne ha).
     */
    int countReservationsOf(Teacher t);
}
