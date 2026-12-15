/**
 * @file ServiceManager.java
 * @brief Punto di accesso unico ai servizi di gestione.
 *
 * Raccoglie le tre interfacce di operazioni (docenti, aule, prenotazioni) e le
 * mette a disposizione dei controller dell'interfaccia grafica. I controller
 * dipendono solo dalle interfacce e non conoscono i manager concreti.
 *
 * @author Manuel Pezzullo
 */

package it.unisa.diem.group25.classroomreservationsoftware.management;

public class ServiceManager {

    private final TeacherOperations teacherOps;
    private final ClassroomOperations classroomOps;
    private final ReservationOperations reservationOps;

    /**
     * @brief Crea il ServiceManager.
     *
     * @pre Nessun parametro è null.
     * @post I tre servizi sono disponibili tramite i relativi getter.
     *
     * @param[in] teacherOps Servizio per i docenti.
     * @param[in] classroomOps Servizio per le aule.
     * @param[in] reservationOps Servizio per le prenotazioni.
     */
    public ServiceManager(TeacherOperations teacherOps, ClassroomOperations classroomOps, ReservationOperations reservationOps) {
        this.teacherOps = teacherOps;
        this.classroomOps = classroomOps;
        this.reservationOps = reservationOps;
    }

    /**
     * @brief Restituisce il servizio per i docenti.
     * @return Le operazioni sui docenti.
     */
    public TeacherOperations getTeacherOperations() {
        return teacherOps;
    }

    /**
     * @brief Restituisce il servizio per le aule.
     * @return Le operazioni sulle aule.
     */
    public ClassroomOperations getClassroomOperations() {
        return classroomOps;
    }

    /**
     * @brief Restituisce il servizio per le prenotazioni.
     * @return Le operazioni sulle prenotazioni.
     */
    public ReservationOperations getReservationOperations() {
        return reservationOps;
    }
}
