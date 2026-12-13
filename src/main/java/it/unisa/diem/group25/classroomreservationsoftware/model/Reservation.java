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
 * data specificata, fino ad un certa data passata come paramatro.
 * 
 * @author Alessandro Scarano
 */

package it.unisa.diem.group25.classroomreservationsoftware.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation implements Comparable<Reservation> {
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
        this.id = id;
        this.groupId = groupId;
        this.classroomID = classroomID;
        this.teacherMailAddr = teacherMailAddr;
        this.activityName = activityName;
        this.activityType = activityType;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.weekRecurrence = weekRecurrence;
        this.weekRecurrenceEndDate = weekRecurrenceEndDate;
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
        this(id, groupId, classroomID, teacherMailAddr, 
            activityName, activityType, reservationDate,
            startTime, endTime, false, null
        );
    }
    
    /**
     * @brief Permette di ottenere l'ID della prenotazione instanziata.
     * 
     * @return ID delle prenotazione.
     */
    public int getId() {
        return this.id;
    }

    /**
     * @brief Permette di ottenere l'ID del gruppo delle prenotazione instanziata.
     * 
     * @return ID del gruppo delle prenotazione.
     */
    public int getGroupId() {
        return this.groupId;
    }

    /**
     * @brief Permette di ottenere l'ID delle classe occupata.
     * 
     * @return ID delle classe occupata.
     */
    public int getClassroomID() {
        return this.classroomID;
    }

    /**
     * @brief Permette di ottenere l'indirizzo email del codente impegnato.
     * 
     * @return Indirizzo email del docente impegnato.
     */
    public String getTeacherMailAddr() {
        return this.teacherMailAddr;
    }

    /**
     * @brief Permette di ottenere il nome dell'attività svolta.
     * 
     * @return Nome dell'attività da svolgere.
     */
    public String getActivityName() {
        return this.activityName;
    }

    /**
     * @brief Permette di ottenere il tipo dell'attività svolta.
     * 
     * @return Tipo dell'attività svolta.
     */
    public String getActivityType() {
        return this.activityType;
    }

    /**
     * @brief Permette di ottenere la data prevista della prenotazione.
     * 
     * @return Data della prenotazione.
     */
    public LocalDate getReservationDate() {
        return this.reservationDate;
    }

    /**
     * @brief Permette di ottenere l'ora del giorno della data in cui inizia l'occpazione.
     * 
     * @return Ora di inizio della prenotazione.
     */
    public LocalTime getStartTime() {
        return this.startTime;
    }

    /**
     * @brief Permette di ottenere l'ora del giorno della data in cui termina l'occpazione.
     * 
     * @return Ora di fine della prenotazione.
     */
    public LocalTime getEndTime() {
        return this.endTime;
    }

    /**
     * @brief Permette di ottenere un valore booleano che specifica se la prenotazione è ricorrente.
     * 
     * @return Valore booleano delle condizione: "La prenotazione è ricorrente".
     */
    public boolean isWeekRecurrence() {
        return this.weekRecurrence;
    }

    /**
     * @brief Permette di ottenere la da data in cui termina la ricorrenza settimanale della prenotazione.
     * 
     * @pre La prenotazione interessata è ricorrente.
     * 
     * @return Data di fine della ricorrenza settimanale.
     */
    public LocalDate getWeekRecurrenceEndDate() {
        return this.weekRecurrenceEndDate;
    }
    
    /**
     * @brief Restituisce true se due prenotazioni sono uguali.
     * 
     * Funzione ereditata dalla classe Object. Come criterio di
     * uguaglianza, due prenotazioni si assumono uguali se hanno lo stesso ID.
     * 
     * @see java.lang.Object#equals(java.lang.Object)
     * 
     * @param object Oggetto della classe Reservation da confrontare.
     * 
     * @return True se l'oggetto passato come parametro è uguale all'oggetto corrente.
     */
    @Override
    public boolean equals(Object object) {
        if (object == null)
            return false;
        if (!(object instanceof Reservation))
            return false;
        Reservation r = (Reservation)object;
        return this.id == r.getId();
    }

    /**
     * @brief Permette di confrontare due oggetti di tipo Reservation.
     * 
     * Funzione implementata dall'interfaccia Comparable. Questa funzione
     * restituisce un valore intero positivo se l'oggetto passato come
     * parametro è inferiore secondo la relazione d'ordine precisata,
     * restituisce un valore intero nullo se è uguale ed un valore negativo
     * se è superiore. La relazione d'ordine da priorità alle prenotazioni
     * con una data precedente.
     * 
     * @see java.lang.Comparable#compareTo(java.lang.Object)
     * 
     * @param reservation Prenotazione da comparare.
     * 
     * @return Valore intero risultante dal confronto tra l'oggetto corrente e quello parametrizzato.
     */
    @Override
    public int compareTo(Reservation reservation) {
        int compare = this.reservationDate.compareTo(reservation.getReservationDate());
        if (compare == 0)
            compare = this.startTime.compareTo(reservation.getStartTime());
            if (compare == 0)
                return this.id - reservation.getId();
        return compare;
    }
}
