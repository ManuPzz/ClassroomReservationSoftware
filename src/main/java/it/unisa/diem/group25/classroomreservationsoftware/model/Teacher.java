/**
 * @file Teacher.java
 * @brief Contiene la classe rappresentativa di un Docente.
 *
 * Teacher rappresenta un docente ed incapsula nome, cognome ed
 * indirizzo email. Questo fnge da identificativo univodo del docente.
 * Due docenti con lo stesso indirizzo email sono da considerarsi uguali.
 *
 * @author Alessandro Scarano
 */

package it.unisa.diem.group25.classroomreservationsoftware.model;

public class Teacher {
    private String name;
    private String lastName;
    private String mailAddr;

    /**
     * @brief Instanzia un nuovo oggetto di tipo Teacher.
     * 
     * Per instanziare è nocessario specificare gli attributi
     * richiesti e non inizializzati in autonomia dell'oggetto.
     * 
     * @param name     Nome del docente.
     * @param lastName Cognome del docente.
     * @param mailAddr Indirizzo email del docente (fa da identificativo).
     */
    public Teacher(String name, String lastName, String mailAddr) {
    }

    /**
     * @brief Permette di ottenere il nome del docente instanziato.
     * 
     * @return Nome del docente.
     */
    public String getName() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere il cognome del docente instanziato.
     * 
     * @return Cognome del docente.
     */
    public String getLastName() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere l'indirizzo email del docente instanziato.
     * 
     * @return Indirizzo email del docente.
     */
    public String getMailAddr() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
