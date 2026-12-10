package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.entities.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.entities.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.entities.Teacher;
import java.util.List;

/**
 * @file ReservationDialogController.java
 * @brief Controller della finestra di inserimento di una prenotazione (IU 4.4).
 *
 * Raccoglie aula, docente responsabile, tipo e denominazione dell'attività,
 * data, ora di inizio e fine ed eventuale ricorrenza settimanale (con data
 * di termine obbligatoria se la ricorrenza è attiva).
 * @author Clemente Meo
 */
public class ReservationDialogController {

    private List<Classroom> classrooms; ///< Aule selezionabili nel menù a tendina.
    private List<Teacher> teachers;     ///< Docenti selezionabili nel menù a tendina.

    /**
     * @brief Crea il controller del dialogo con le liste per i menù a tendina.
     *
     * @pre classrooms != null && teachers != null
     *
     * @param[in] classrooms Aule presenti in archivio.
     * @param[in] teachers Docenti presenti in archivio.
     * @return Istanza configurata di ReservationDialogController.
     */
    public static ReservationDialogController create(List<Classroom> classrooms, List<Teacher> teachers) {
        return null;
    }

    /**
     * @brief Mostra il dialogo (modale) e attende la scelta dell'utente.
     *
     * Se i campi obbligatori mancano o sono incoerenti (es. ora di fine prima
     * dell'inizio), mostra l'errore con DialogHelper e lascia il dialogo aperto.
     *
     * @return La Reservation compilata se l'utente conferma, null se annulla.
     * @see DialogHelper::showError(String, String)
     */
    public Reservation showDialog() {
        return null;
    }
}
