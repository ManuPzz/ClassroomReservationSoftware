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

public class Teacher implements Comparable<Teacher> {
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
        this.name = name;
        this.lastName = lastName;
        this.mailAddr = mailAddr;
    }

    /**
     * @brief Permette di ottenere il nome del docente instanziato.
     * 
     * @return Nome del docente.
     */
    public String getName() {
        return this.name;
    }

    /**
     * @brief Permette di ottenere il cognome del docente instanziato.
     * 
     * @return Cognome del docente.
     */
    public String getLastName() {
        return this.lastName;
    }

    /**
     * @brief Permette di ottenere l'indirizzo email del docente instanziato.
     * 
     * @return Indirizzo email del docente.
     */
    public String getMailAddr() {
        return this.mailAddr;
    }

    /**
     * @brief Restituisce true se due docenti sono uguali.
     * 
     * Funzione ereditata dalla classe Object. Come criterio di
     * uguaglianza, due docenti si assumono uguali se hanno
     * lo stesso indirizzo email.
     * 
     * @see java.lang.Object#equals(java.lang.Object)
     * 
     * @param object Oggetto della classe Teacher da confrontare.
     * 
     * @return True se l'oggetto passato come parametro è uguale all'oggetto corrente.
     */
    @Override
    public boolean equals(Object object) {
        if (object == null)
            return false;
        if (!(object instanceof Teacher))
            return false;
        Teacher r = (Teacher)object;
        return this.mailAddr.equals(r.getMailAddr());
    }

    /**
     * @brief Permette di confrontare due oggetti di tipo Teacher.
     * 
     * Funzione implementata dall'interfaccia Comparable. Questa funzione
     * restituisce un valore intero positivo se l'oggetto passato come
     * parametro è inferiore secondo la relazione d'ordine precisata,
     * restituisce un valore intero nullo se è uguale ed un valore negativo
     * se è superiore. La relazione d'ordine segue un ordine lessicografico
     * prima sul cognome del docente, se il cognome è uguale sul nome e se
     * anche il nome è uguale sull'indirizzo email.
     * 
     * @see java.lang.Comparable#compareTo(java.lang.Object)
     * 
     * @param classroom Classe da comparare.
     * 
     * @return Valore intero risultante dal confronto tra l'oggetto corrente e quello parametrizzato.
     */
    @Override
    public int compareTo(Teacher teacher) {
        int compare = this.lastName.compareTo(teacher.getLastName());
        if (compare == 0) {
            compare = this.name.compareTo(teacher.getName());
            if (compare == 0)
                return this.mailAddr.compareTo(teacher.getMailAddr());
            return compare;
        }
        return compare;
    }
}
