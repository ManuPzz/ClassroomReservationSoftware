/**
 * @file ClassroomOperations.java
 * @brief Operazioni disponibili sull'archivio delle aule.
 *
 * L'aula è identificata da un codice numerico univoco, che non può essere
 * modificato dopo l'inserimento.
 * L'eliminazione di un'aula comporta anche l'eliminazione delle prenotazioni
 * che la riguardano (la conferma all'utente è responsabilità dell'interfaccia
 * grafica, che può usare countReservationsOf() per sapere se serve).
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;

import java.util.List;

public interface ClassroomOperations {

    /**
     * @brief Restituisce tutte le aule registrate.
     *
     * @post La lista è ordinata per nome e, a parità di nome, per codice; è vuota se non ci sono aule.
     *
     * @return Lista delle aule.
     */
    List<Classroom> getClassrooms();

    /**
     * @brief Cerca le aule che soddisfano un criterio.
     *
     * I criteri ammessi sono:
     * "Name": il nome dell'aula contiene il valore (senza distinzione tra maiuscole e minuscole);
     * "Id": il codice dell'aula contiene le cifre indicate;
     * "Capacity": la capienza dell'aula è maggiore o uguale al valore (capienza minima).
     * Se value è vuoto vengono restituite tutte le aule. Un criterio diverso da quelli ammessi produce una lista vuota.
     *
     * @pre criterion non è null; value non è null; per "Capacity" value, se non vuoto, è un numero intero.
     * @post La lista contiene solo le aule corrispondenti, ordinate per nome e, a parità di nome, per codice.
     *
     * @param[in] criterion Campo su cui filtrare ("Name", "Id" oppure "Capacity").
     * @param[in] value Valore da cercare.
     * @return Lista delle aule trovate (vuota se nessuna corrisponde).
     *
     * @throws InvalidDataException se il criterio è "Capacity" e il valore non è un numero intero.
     */
    List<Classroom> findClassrooms(String criterion, String value) throws InvalidDataException;

    /**
     * @brief Registra una nuova aula.
     *
     * @pre c non è null; nome, edificio e piano dell'aula non hanno valori nulli.
     * @post L'aula è presente nell'archivio e l'archivio è salvato su file.
     *
     * @param[in] c Aula da inserire.
     *
     * @throws DuplicateKeyException se esiste già un'aula con lo stesso codice.
     * @throws InvalidDataException se la capienza non è maggiore di zero.
     * @throws ArchiveException se il salvataggio su file fallisce (in tal caso l'aula non viene inserita).
     */
    void addClassroom(Classroom c) throws DuplicateKeyException, InvalidDataException, ArchiveException;

    /**
     * @brief Modifica i dati di un'aula.
     *
     * Il codice non può essere modificato: l'aula da aggiornare è quella
     * che ha lo stesso codice di updated.
     *
     * @pre updated non è null; esiste un'aula con lo stesso codice di updated.
     * @post L'aula è sostituita da updated e l'archivio è salvato su file.
     *
     * @param[in] updated Nuovi dati dell'aula.
     *
     * @throws EntityNotFoundException se non esiste un'aula con lo stesso codice di updated.
     * @throws InvalidDataException se la capienza non è maggiore di zero.
     * @throws ArchiveException se il salvataggio su file fallisce (in tal caso l'aula torna ai dati precedenti).
     */
    void updateClassroom(Classroom updated) throws EntityNotFoundException, InvalidDataException, ArchiveException;

    /**
     * @brief Elimina un'aula e tutte le prenotazioni che la riguardano.
     *
     * @pre Esiste un'aula con codice id.
     * @post L'aula e le sue prenotazioni non sono più nell'archivio.
     *
     * @param[in] id Codice dell'aula da eliminare.
     *
     * @throws EntityNotFoundException se non esiste un'aula con quel codice.
     * @throws ArchiveException se il salvataggio su file fallisce. In questo caso l'aula viene reinserita, ma le prenotazioni già eliminate non vengono ripristinate.
     */
    void deleteClassroom(int id) throws EntityNotFoundException, ArchiveException;

    /**
     * @brief Conta le prenotazioni (occorrenze comprese) che riguardano un'aula.
     *
     * @post Nessuna modifica all'archivio.
     *
     * @param[in] c Aula di cui contare le prenotazioni.
     * @return Numero di prenotazioni dell'aula (0 se non ne ha o se c è null).
     */
    int countReservationsOf(Classroom c);
}