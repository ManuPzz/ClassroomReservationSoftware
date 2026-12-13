/**
 * @file Classroom.java
 * @brief Contiene la classe rappresentativa di un'aula.
 *
 * Classroom è la classe rappresentativa di un'aula, questa incapsula
 * un'identificativo univoco, il nome, l'edificio, il piano e la capacità
 * di quest'ultima. Se due aule hanno lo stesso identificativo univoco
 * sono da considerarsi uguali.
 *
 * @author Alessandro Scarano
 */

package it.unisa.diem.group25.classroomreservationsoftware.model;

public class Classroom implements Comparable<Classroom> {
    private int id;
    private String name;
    private String building;
    private int floor;
    private int capacity;

    /**
     * @brief Instanzia un nuovo oggetto di tipo Classroom.
     * 
     * Per instanziare è nocessario specificare gli attributi
     * richiesti e non inizializzati in autonomia dell'oggetto.
     * 
     * @param id       Valore identificativo dell'aula.
     * @param name     Nome dell'aula.
     * @param building Nome dell'edificio dell'aula.
     * @param floor    Piano nell'edificio dell'aula.
     * @param capacity Nomero di posti disponibili nell'aula.
     */
    public Classroom(int id, String name, String building, int floor, int capacity) {
        this.id = id;
        this.name = name;
        this.building = building;
        this.floor = floor;
        this.capacity = capacity;
    }

    /**
     * @brief Permette di ottenere l'ID dell'aula instanziata.
     * 
     * @return ID dell'aula.
     */
    public int getId() {
        return this.id;
    }

    /**
     * @brief Permette di ottenere il nome dell'aula instanziata.
     * 
     * @return Nome dell'aula.
     */
    public String getName() {
        return this.name;
    }

    /**
     * @brief Permette di ottenere il nome dell'edificio dell'aula instanziata.
     * 
     * @return Nome dell'edificio dell'aula.
     */
    public String getBuilding() {
        return this.building;
    }

    /**
     * @brief Permette di ottenere il piano nell'edificio dell'aula instanziata.
     * 
     * @return Piano nell'edificio dell'aula instanziata.
     */
    public int getFloor() {
        return this.floor;
    }

    /**
     * @brief Permette di ottenere il valore del numero di posti disponibili nell'aula.
     * 
     * @return Numero di posti disponibili nell'aula.
     */
    public int getCapacity() {
        return this.capacity;
    }

    /**
     * @brief Restituisce true se due classi sono uguali.
     * 
     * Funzione ereditata dalla classe Object. Come criterio di
     * uguaglianza, due classi si assumono uguali se hanno lo stesso ID.
     * 
     * @see java.lang.Object#equals(java.lang.Object)
     * 
     * @param object Oggetto della classe Classroom da confrontare.
     * 
     * @return True se l'oggetto passato come parametro è uguale all'oggetto corrente.
     */
    @Override
    public boolean equals(Object object) {
        if (object == null)
            return false;
        if (!(object instanceof Classroom))
            return false;
        Classroom c = (Classroom)object;
        return this.id == c.getId();
    }

    /**
     * @brief Permette di confrontare due oggetti di tipo Classroom.
     * 
     * Funzione implementata dall'interfaccia Comparable. Questa funzione
     * restituisce un valore intero positivo se l'oggetto passato come
     * parametro è inferiore secondo la relazione d'ordine precisata,
     * restituisce un valore intero nullo se è uguale ed un valore negativo
     * se è superiore. La relazione d'ordine segue un ordine lessicografico
     * sul nome della classe.
     * 
     * @see java.lang.Comparable#compareTo(java.lang.Object)
     * 
     * @param classroom Oggetto della classe Classroom da comparare.
     * 
     * @return Valore intero risultante dal confronto tra l'oggetto corrente e quello parametrizzato.
     */
    @Override
    public int compareTo(Classroom classroom) {
        int compare = this.name.compareTo(classroom.getName());
        if (compare == 0) {
            return this.id - classroom.getId();
        }
        return compare;
    }
}
