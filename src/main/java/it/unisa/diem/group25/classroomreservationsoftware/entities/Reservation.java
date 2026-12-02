package it.unisa.diem.group25.classroomreservationsoftware.entities;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation {
    private int reservedClassroomID;
    private String responsibileTeacherMailAddr;
    private String activityDescription;
    private String activityType;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean weekRecurrence;
    private LocalDate weekRecurrenceEndDate;

    public Reservation(
        int reservedClassroomID,
        String responsibleTeacherMailAddr,
        String activityDescription,
        String activityType,
        LocalDate reservationDate,
        LocalTime startTime,
        LocalTime endTime,
        boolean weekRecurrence,
        LocalDate weekRecurrenceEndDate
    ) {

    }

    public Reservation(
        int reservedClassroomID,
        String responsibleTeacherMailAddr,
        String activityDescription,
        String activityType,
        LocalDate reservationDate,
        LocalTime startTime,
        LocalTime endTime
    ) {

    }

    public int getReservedClassroomID() {

    }

    public String getResponsibileTeacherMailAddr() {

    }

    public String getActivityDescription() {

    }

    public String getActivityType() {

    }

    public LocalDate getReservationDate() {

    }

    public LocalTime getStartTime() {

    }

    public LocalTime getEndTime() {

    }
    
    public boolean getWeekRecurrence() {

    }

    public LocalDate getWeekRecurrenceEndDate() {

    }
}
