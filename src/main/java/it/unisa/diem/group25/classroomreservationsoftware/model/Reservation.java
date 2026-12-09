/**
 * @file Reservation.java
 * @brief Contiene la classe rappresentativa di una prenotazione.
 *
 * La classe Reservation, rappresenta la prenotazione di un'aula.
 * Questa dispone di un'ID univoco, delle chiavi relative ai valori
 * della classe e il docente assegnati. Incapsula inoltre informazioni
 * relative alla fascia oraria impegnata e all'eventuale ricorrenza
 * settimanale di quest'ultima. Se una prenotazione e ricorrente, i suoi
 * effetti si ripetono per ogni giorno settimanale uguale a quello della
 * data specificata, fino ad un certa data passato come paramatro.
 * 
 * @author Alessandro Scarano
 */

package it.unisa.diem.group25.classroomreservationsoftware.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation {
    private int id;
    private int groupId;
    private int classroomID;
    private String teacherMailAddr;
    private String activityName;
    private String activityType;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean weekRecurrence;
    private LocalDate weekRecurrenceEndDate;

    /**
     * @brief Instanzia un nuovo oggetto di tipo Reservation.
     * 
     * Per instanziare è nocessario specificare gli attributi
     * richiesti e non inizializzati in autonomia dell'oggetto.
     * 
     * @param id                    Valore identificativo della prenotazione.
     * @param groupId               Valore identificativo del gruppo delle prenotazione.
     * @param classroomID           Valore identificativo dell'aula interessata.
     * @param teacherMailAddr       Indirizo email del docente interessato (è anche identificativo del docente).
     * @param activityName          Nome dell'attività da svolgere durante l'occupazione dell'aula.
     * @param activityType          Tipo dell'attività da svolgere durante l'occupazione dell'aula.
     * @param reservationDate       Data delle prenotazione (specifica solo il giorno).
     * @param startTime             Ora, nel giorno delle data specificata, da cui l'aula e il docente sono da considerarsi occupati.
     * @param endTime               Ora, nel giorno delle data specificata, in cui l'aula e il docente tornano ad essere liberi.
     * @param weekRecurrence        Indica se la prenotazione è ricorrente.
     * @param weekRecurrenceEndDate Indica la data in cui termina la ricorrenza della prenotazione.
     */
    public Reservation(int id, int groupId, int classroomID, String teacherMailAddr,
                       String activityName, String activityType, LocalDate reservationDate,
                       LocalTime startTime, LocalTime endTime, boolean weekRecurrence,
                       LocalDate weekRecurrenceEndDate) {
    }

    /**
     * @brief Instanzia un nuovo oggetto di tipo Reservation.
     * 
     * Per instanziare è nocessario specificare gli attributi
     * richiesti e non inizializzati in autonomia dell'oggetto.
     * 
     * @param id              Valore identificativo della prenotazione.
     * @param groupId         Valore identificativo del gruppo delle prenotazione.
     * @param classroomID     Valore identificativo dell'aula interessata.
     * @param teacherMailAddr Indirizo email del docente interessato (è anche identificativo del docente).
     * @param activityName    Nome dell'attività da svolgere durante l'occupazione dell'aula.
     * @param activityType    Tipo dell'attività da svolgere durante l'occupazione dell'aula.
     * @param reservationDate Data delle prenotazione (specifica solo il giorno).
     * @param startTime       Ora, nel giorno delle data specificata, da cui l'aula e il docente sono da considerarsi occupati.
     * @param endTime         Ora, nel giorno delle data specificata, in cui l'aula e il docente tornano ad essere liberi.
     */
    public Reservation(int id, int groupId, int classroomID, String teacherMailAddr,
                       String activityName, String activityType, LocalDate reservationDate,
                       LocalTime startTime, LocalTime endTime) {
    }
    
    /**
     * @brief Permette di ottenere l'ID della prenotazione instanziata.
     * 
     * @return ID delle prenotazione.
     */
    public int getId() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere l'ID del gruppo delle prenotazione instanziata.
     * 
     * @return ID del gruppo delle prenotazione.
     */
    public int getGroupId() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere l'ID delle classe occupata.
     * 
     * @return ID delle classe occupata.
     */
    public int getClassroomID() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere l'indirizzo email del codente impegnato.
     * 
     * @return Indirizzo email del docente impegnato.
     */
    public String getTeacherMailAddr() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere il nome dell'attività svolta.
     * 
     * @return Nome dell'attività da svolgere.
     */
    public String getActivityName() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere il tipo dell'attività svolta.
     * 
     * @return Tipo dell'attività svolta.
     */
    public String getActivityType() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere la data prevista della prenotazione.
     * 
     * @return Data della prenotazione.
     */
    public LocalDate getReservationDate() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere l'ora del giorno della data in cui inizia l'occpazione.
     * 
     * @return Ora di inizio della prenotazione.
     */
    public LocalTime getStartTime() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere l'ora del giorno della data in cui termina l'occpazione.
     * 
     * @return Ora di fine della prenotazione.
     */
    public LocalTime getEndTime() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere un valore booleano che specifica se la prenotazione è ricorrente.
     * 
     * @return Valore booleano delle condizione: "La prenotazione è ricorrente".
     */
    public boolean isWeekRecurrence() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * @brief Permette di ottenere la da data in cui termina la ricorrenza settimanale della prenotazione.
     * 
     * @pre La prenotazione interessata è ricorrente.
     * 
     * @return Data di fine della ricorrenza settimanale.
     */
    public LocalDate getWeekRecurrenceEndDate() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
