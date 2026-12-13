/**
 * @file ManagementException.java
 * @brief Eccezione di base per gli errori del livello di gestione.
 *
 * Tutte le eccezioni "di business" del package management (chiave duplicata,
 * dati non validi, entità inesistente, sovrapposizioni) derivano da questa classe.
 * I livelli superiori possono quindi intercettare con un solo catch qualunque
 * errore di gestione.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

public class ManagementException extends Exception {

    /**
     * @brief Crea l'eccezione con un messaggio descrittivo.
     *
     * @param[in] message Descrizione dell'errore, mostrabile all'utente.
     */
    public ManagementException(String message) {
        super(message);
    }
}
