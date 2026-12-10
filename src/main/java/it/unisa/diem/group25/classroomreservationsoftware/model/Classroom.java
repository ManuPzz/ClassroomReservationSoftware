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

public class Classroom {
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
    }

    /**
     * @brief Permette di ottenere l'ID dell'aula instanziata.
     * 
     * @return ID dell'aula.
     */
    public int getId() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere il nome dell'aula instanziata.
     * 
     * @return Nome dell'aula.
     */
    public String getName() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere il nome dell'edificio dell'aula instanziata.
     * 
     * @return Nome dell'edificio dell'aula.
     */
    public String getBuilding() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere il piano nell'edificio dell'aula instanziata.
     * 
     * @return Piano nell'edificio dell'aula instanziata.
     */
    public int getFloor() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere il valore del numero di posti disponibili nell'aula.
     * 
     * @return Numero di posti disponibili nell'aula.
     */
    public int getCapacity() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
