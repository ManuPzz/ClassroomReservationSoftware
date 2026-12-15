/**
 * @file ReservationFileHandler.java
 * @brief Gestore del file di testo dei prenotazioni.
 *
 * Definisce il formato di una riga per l'entita' Reservation.
 *
 * @author gpardini2
 *
 */
package it.unisa.diem.group25.classroomreservationsoftware.archive;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;

/**
 * @brief Gestore di file testuali per l'entita' Reservation.
 */
public class ReservationFileHandler extends TextFileHandler<Reservation> {

    /**
     * @brief Costruisce il gestore per il file indicato.
     *
     * @pre path non e' null.
     *
     * @param[in] path percorso del file dei prenotazioni.
     *
     */
    public ReservationFileHandler(Path path) {
        super(path);
    }

    /**
     * @brief Converte una riga di testo in un oggetto Reservation.
     *
     * @param[in] line riga letta dal file.
     *
     * @return l'oggetto Reservation corrispondente.
     *
     * @throws IllegalArgumentException se la riga non rispetta il formato atteso.
     *
     */
    @Override
    protected Reservation parse(String line) {
        String[] item = line.split(";",-1); // Creo un array con gli elementi, un elemento finisce quando incontra ; 
        if(item.length !=11){
            throw new IllegalArgumentException("Attese 11 colonne trovate " + item.length); // Se la riga non ha 11 colonne il file è malformato
        }

        try{
            int id = Integer.parseInt(item[0].trim()); // Converto al formato giusto tutti i dati che non siano string
            int groupId = Integer.parseInt(item[1].trim());
            int classroomId = Integer.parseInt(item[2].trim());
            String teacherMailAddr = item[3].trim();
            String activityName = item[4].trim();
            String activityType = item[5].trim();
            LocalDate reservationDate = LocalDate.parse(item[6].trim());
            LocalTime startTime = LocalTime.parse(item[7].trim());
            LocalTime endTime = LocalTime.parse(item[8].trim());
            boolean weekRecurrence = Boolean.parseBoolean(item[9].trim());
            LocalDate weekRecurrenceEndDate =  item[10].trim().isEmpty() ? null : LocalDate.parse(item[10].trim());

            return new Reservation(id,groupId,classroomId,teacherMailAddr,activityName,activityType,reservationDate,startTime,endTime,weekRecurrence,weekRecurrenceEndDate);
        }catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data o ora non valida: " + e.getMessage(), e); // Se il LocalDate o il LocalTime è in formato sbagliato lancia un exception
        }
    }

    /**
     * @brief Converte un oggetto Reservation nella riga di testo da scrivere.
     *
     * @param[in] item entita' da convertire.
     *
     * @return la riga di testo corrispondente.
     *
     */
    @Override
    protected String format(Reservation item) {
        return String.join(";",
            String.valueOf(item.getId()),
            String.valueOf(item.getGroupId()),
            String.valueOf(item.getClassroomID()),
            item.getTeacherMailAddr(),
            item.getActivityName(),
            item.getActivityType(),
            item.getReservationDate().toString(),
            item.getStartTime().toString(),
            item.getEndTime().toString(),
            String.valueOf(item.isWeekRecurrence()),
            item.getWeekRecurrenceEndDate() == null ? "" : item.getWeekRecurrenceEndDate().toString());  //Usa i metodi getter e unisce i dati con formato xx;yy;zz
    }
}
