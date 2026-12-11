/**
 * @file ClassroomOperations.java
 * @brief Operazioni disponibili sull'archivio delle aule.
 *
 * L'aula è identificata da un codice numerico univoco.
 * L'eliminazione di un'aula comporta anche l'eliminazione delle prenotazioni
 * che la riguardano (la conferma all'utente è responsabilità dell'interfaccia
 * grafica, che può usare countReservationsOf() per sapere se serve).
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;

import java.util.List;

public interface ClassroomOperations {

    /**
     * @brief Restituisce tutte le aule registrate.
     *
     * @post La lista è ordinata per codice; è vuota se non ci sono aule.
     *
     * @return Lista delle aule (mai null).
     */
    List<Classroom> getClassrooms();

    /**
     * @brief Cerca le aule che soddisfano un criterio.
     *
     * @pre criterion è il criterio con cui filtrare (nome, id o capacità minima);
     *      value non è null né vuoto e, per ID e capienza, è un numero intero.
     * @post La lista contiene solo le aule corrispondenti, ordinate per codice.
     *
     * @param[in] criterion Campo su cui filtrare.
     * @param[in] value Valore da cercare.
     * @return Lista delle aule trovate (vuota se nessuna corrisponde).
     *
     * @throws InvalidDataException se il criterio non è riconosciuto o il valore non è utilizzabile.
     */
    List<Classroom> findClassrooms(String criterion, String value) throws InvalidDataException;

    /**
     * @brief Registra una nuova aula.
     *
     * @pre c non è null; i campi sono validi (nome, edificio non vuoti, piano e capienza coerenti).
     * @post L'aula è presente nell'archivio e l'archivio è salvato su file.
     *
     * @param[in] c Aula da inserire.
     *
     * @throws DuplicateKeyException se esiste già un'aula con lo stesso codice.
     * @throws InvalidDataException se i dati dell'aula non sono validi.
     */
    void addClassroom(Classroom c) throws DuplicateKeyException, InvalidDataException;

    /**
     * @brief Modifica i dati di un'aula.
     *
     * @pre Esiste un'aula con codice oldId; updated contiene dati validi.
     * @post L'aula è sostituita da updated e l'archivio è salvato su file.
     *
     * @param[in] oldId Codice con cui l'aula è attualmente registrata.
     * @param[in] updated Nuovi dati dell'aula.
     *
     * @throws EntityNotFoundException se non esiste un'aula con codice oldId.
     * @throws DuplicateKeyException se il nuovo codice è già usato da un'altra aula.
     * @throws InvalidDataException se i nuovi dati non sono validi.
     */
    void updateClassroom(int oldId, Classroom updated) throws DuplicateKeyException, EntityNotFoundException, InvalidDataException;

    /**
     * @brief Elimina un'aula e tutte le prenotazioni che la riguardano.
     *
     * @pre Esiste un'aula con codice id.
     * @post L'aula e le sue prenotazioni non sono più nell'archivio.
     *
     * @param[in] id Codice dell'aula da eliminare.
     *
     * @throws EntityNotFoundException se non esiste un'aula con quel codice.
     */
    void deleteClassroom(int id) throws EntityNotFoundException;

    /**
     * @brief Conta le prenotazioni (occorrenze comprese) che riguardano un'aula.
     *
     * @pre c non è null.
     * @post Nessuna modifica all'archivio.
     *
     * @param[in] c Aula di cui contare le prenotazioni.
     * @return Numero di prenotazioni dell'aula (0 se non ne ha).
     */
    int countReservationsOf(Classroom c);
}
