/**
 * @file Archive.java
 * @brief Interfaccia generica di un archivio di dati in memoria.
 *
 * Un archivio mantiene in memoria la collezione di entita' di un certo
 * tipo e ne consente il salvataggio persistente.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

/**
 * @brief Contratto comune degli archivi di docenti, aule e prenotazioni.
 *
 * @tparam C tipo della collezione di dati gestita dall'archivio.
 */
public interface Archive<C> {

    /**
     * @brief Restituisce i dati contenuti nell'archivio.
     *
     * Fornisce l'accesso diretto alla collezione in memoria, che i
     * manager possono modificare prima di richiedere il salvataggio.
     *
     * @return la collezione di dati dell'archivio.
     *
     */
    C getData();

    /**
     * @brief Salva su storage i dati correnti dell'archivio.
     *
     * Rende persistente lo stato attuale della collezione in memoria.
     *
     * @post I dati salvati coincidono con quelli presenti in memoria.
     *
     * @throws ArchiveException se la scrittura non va a buon fine.
     *
     */
    void save() throws ArchiveException;
}
